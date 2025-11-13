package com.jemmy.framework.admin.authorization;

import com.jemmy.framework.utils.value.EntityValue;

import java.util.ArrayList;
import java.util.List;

public class AdminAuthorization extends EntityValue<List<AuthorizationItem>> {

    private final static List<AuthorizationItem> authority = new ArrayList<>();

    AdminAuthorization() {
        super(authority);
    }

    public static void add(AuthorizationItem value) {
        authority.add(value);
    }

    public static List<AuthorizationItem> get() {
        return authority;
    }
}
