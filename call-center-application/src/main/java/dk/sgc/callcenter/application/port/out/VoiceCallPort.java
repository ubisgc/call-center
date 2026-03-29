package dk.sgc.callcenter.application.port.out;

import dk.sgc.callcenter.application.command.CallInitResult;
import dk.sgc.callcenter.application.command.CallRequest;

public interface VoiceCallPort {
    CallInitResult initiateCall(CallRequest request);
}
