package dk.sgc.callcenter.adapter.out.call.mock;

import dk.sgc.callcenter.application.command.CallInitResult;
import dk.sgc.callcenter.application.command.CallRequest;
import dk.sgc.callcenter.application.port.out.VoiceCallPort;

import java.util.UUID;
import java.util.logging.Logger;

public class MockVoiceCallAdapter implements VoiceCallPort {

    private static final Logger log = Logger.getLogger(MockVoiceCallAdapter.class.getName());

    @Override
    public CallInitResult initiateCall(CallRequest request) {
        String maskedPhone = maskPhoneNumber(request.targetPhone());
        log.info("MOCK CALL to " + maskedPhone
                + " (" + request.targetName() + ")"
                + ": " + request.messageText());

        String callSid = "MOCK-CALLSID-" + UUID.randomUUID();
        return CallInitResult.success(callSid);
    }

    private String maskPhoneNumber(String phone) {
        if (phone == null || phone.length() < 4) {
            return "****";
        }
        String suffix = phone.substring(phone.length() - 4);
        return "****" + suffix;
    }
}
