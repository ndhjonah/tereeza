package com.tereeza.service;

import com.tereeza.exception.NotFoundException;
import com.tereeza.model.IssueCase;
import com.tereeza.model.Role;
import com.tereeza.repository.IssueCaseRepository;
import com.tereeza.auth.CurrentUser;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
class CaseAccess {

    private final IssueCaseRepository cases;

    CaseAccess(IssueCaseRepository cases) {
        this.cases = cases;
    }

    IssueCase load(CurrentUser user, long caseId) {
        if (user.agencyId() == null) {
            throw notFound();
        }
        IssueCase issueCase = cases.findByIdAndAgencyId(caseId, user.agencyId()).orElseThrow(CaseAccess::notFound);
        if (user.role() == Role.TECHNICIAN && !Objects.equals(issueCase.getAssigneeId(), user.id())) {
            throw notFound();
        }
        return issueCase;
    }

    private static NotFoundException notFound() {
        return new NotFoundException("Case not found.");
    }
}
