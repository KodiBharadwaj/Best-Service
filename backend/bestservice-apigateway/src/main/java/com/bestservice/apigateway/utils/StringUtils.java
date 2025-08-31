package com.bestservice.apigateway.utils;

import com.bestservice.apigateway.utils.enums.UserRoles;

import java.util.Map;

public class StringUtils {

    private StringUtils() {}

    public static final Map<Integer, String> userRoleAssociation = Map.of(1, UserRoles.ADMIN.name(), 2, UserRoles.USER.name());

    public static final String DATE_TIME_PATTERN = "MM/dd/yyyy HH:mm:ss";
}
