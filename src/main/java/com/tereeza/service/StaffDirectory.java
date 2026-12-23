package com.tereeza.service;

import com.tereeza.dto.response.TechnicianView;
import com.tereeza.exception.FieldValidationException;
import com.tereeza.model.AppUser;
import com.tereeza.model.Role;
import com.tereeza.repository.UserRepository;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StaffDirectory {

    private final UserRepository users;

    StaffDirectory(UserRepository users) {
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<TechnicianView> technicians(long agencyId) {
        return users.findByAgencyIdAndRoleAndEnabledTrueOrderByFullName(agencyId, Role.TECHNICIAN).stream()
                .map(u -> new TechnicianView(u.getId(), u.getFullName()))
                .toList();
    }

    @Transactional(readOnly = true)
    public AppUser requireTechnician(long agencyId, long userId) {
        return users.findById(userId)
                .filter(u -> u.getRole() == Role.TECHNICIAN
                        && u.isEnabled()
                        && Long.valueOf(agencyId).equals(u.getAgencyId()))
                .orElseThrow(() -> new FieldValidationException("technicianId", "Choose a technician from your agency"));
    }

    @Transactional(readOnly = true)
    public Map<Long, String> names(Collection<Long> userIds) {
        Map<Long, String> names = new HashMap<>();
        users.findAllById(userIds).forEach(u -> names.put(u.getId(), u.getFullName()));
        return names;
    }
}
