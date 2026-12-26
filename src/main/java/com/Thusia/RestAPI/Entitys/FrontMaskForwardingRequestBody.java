package com.Thusia.RestAPI.Entitys;

// Enable/disable forwarding of a mask to the user's real address (the Joomla username).
public class FrontMaskForwardingRequestBody {
    private String username;
    private String maskEmail;
    private boolean enabled;

    public String getUsername() {
        return username;
    }

    public String getMaskEmail() {
        return maskEmail;
    }

    public boolean isEnabled() {
        return enabled;
    }
}
