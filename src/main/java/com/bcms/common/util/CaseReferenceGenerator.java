package com.bcms.common.util;

import java.security.SecureRandom;

public final class CaseReferenceGenerator {
    private static final SecureRandom RND = new SecureRandom();
    private CaseReferenceGenerator() {}

    public static String generate() {
        int year = java.time.Year.now().getValue();
        int n = 100000 + RND.nextInt(900000);
        return "BCMS-" + year + "-" + n;
    }
}
