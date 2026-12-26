package com.newspaperanalyzer.newspaperanalyzer;

import java.util.regex.Pattern;

public class EducationDetector {

    private static final String[] KEYWORDS = {
            "education",
            "university",
            "college",
            "school",
            "student",
            "students",
            "admission",
            "scholarship",
            "examination",
            "curriculum",
            "academic",
            "research",
            "faculty",
            "higher education",
            "ugc",
            "aicte",
            "iit",
            "iim",
            "neet",
            "jee",
            "campus",
            "degree"
    };

    public boolean isEducationRelated(String text) {

        if (text == null || text.isBlank()) {
            return false;
        }

        for (String keyword : KEYWORDS) {

            String regex = "(?i)\\b"
                    + Pattern.quote(keyword)
                    + "\\b";

            if (Pattern.compile(regex)
                    .matcher(text)
                    .find()) {

                return true;
            }
        }

        return false;
    }
}