package com.tereeza.service;

import com.tereeza.model.CaseStatus;
import com.tereeza.model.IssueCase;
import com.tereeza.model.Role;
import com.tereeza.auth.CurrentUser;
import java.util.ArrayList;
import java.util.List;
final class CaseActions {

    static final String ASSIGN = "ASSIGN";
    static final String REJECT = "REJECT";
    static final String CLOSE = "CLOSE";
    static final String ADD_NOTE = "ADD_NOTE";
    static final String REOPEN = "REOPEN";

    private CaseActions() {
    }

    static boolean isManager(CurrentUser user) {
        return user.role() == Role.AGENCY_ADMIN || user.role() == Role.SUPERVISOR;
    }

    static List<String> allowedFor(CurrentUser user, IssueCase c) {
        boolean manager = isManager(user);
        boolean assignee = c.getAssigneeId() != null && c.getAssigneeId() == user.id();
        CaseStatus status = c.getStatus();
        List<String> actions = new ArrayList<>();

        if (manager && status.isOpen()) {
            actions.add(ASSIGN);
            actions.add(REJECT);
        }
        if (status == CaseStatus.BEING_FIXED && (manager || assignee)) {
            actions.add(CLOSE);
        }
        if (status.isOpen() && (manager || assignee)) {
            actions.add(ADD_NOTE);
        }
        if (manager && !status.isOpen()) {
            actions.add(REOPEN);
        }
        return actions;
    }
}
