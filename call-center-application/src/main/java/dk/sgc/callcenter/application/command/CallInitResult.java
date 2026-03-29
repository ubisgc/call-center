package dk.sgc.callcenter.application.command;

public record CallInitResult(String providerCallId, boolean success, String errorMessage) {

    public static CallInitResult success(String sid) {
        return new CallInitResult(sid, true, null);
    }

    public static CallInitResult failure(String msg) {
        return new CallInitResult(null, false, msg);
    }
}
