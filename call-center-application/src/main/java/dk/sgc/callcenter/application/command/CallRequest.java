package dk.sgc.callcenter.application.command;

public record CallRequest(
        String targetPhone,
        String targetName,
        String messageText,
        String callbackUrl,
        int timeoutSeconds
) {}
