package com.example.demo.util;

public final class TenantIndexNames {

    private TenantIndexNames() {
    }

    public static String docsIndex(String tenantId) {
        return "tenant_" + tenantId.replace("-", "_") + "_docs";
    }
}
