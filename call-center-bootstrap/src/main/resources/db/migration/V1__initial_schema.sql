CREATE TABLE team (
    id                UUID PRIMARY KEY,
    name              VARCHAR(100) NOT NULL UNIQUE,
    display_name      VARCHAR(200) NOT NULL,
    call_cap_per_hour INT NOT NULL DEFAULT 5,
    created_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);

CREATE TABLE team_member (
    id         UUID PRIMARY KEY,
    team_id    UUID NOT NULL REFERENCES team(id) ON DELETE CASCADE,
    name       VARCHAR(200) NOT NULL,
    phone      VARCHAR(30)  NOT NULL,
    role       VARCHAR(30)  NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE  NOT NULL DEFAULT now()
);
CREATE INDEX idx_team_member_team_id ON team_member(team_id);

CREATE TABLE on_call_entry (
    id             UUID PRIMARY KEY,
    team_id        UUID NOT NULL REFERENCES team(id) ON DELETE CASCADE,
    team_member_id UUID NOT NULL REFERENCES team_member(id) ON DELETE CASCADE,
    valid_from     TIMESTAMP WITH TIME ZONE NOT NULL,
    valid_until    TIMESTAMP WITH TIME ZONE,
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);

CREATE TABLE alert_event (
    id          UUID PRIMARY KEY,
    fingerprint VARCHAR(255) NOT NULL,
    alert_name  VARCHAR(200) NOT NULL,
    team        VARCHAR(100) NOT NULL,
    stf         VARCHAR(200),
    description TEXT,
    status      VARCHAR(20)  NOT NULL,
    raw_payload TEXT         NOT NULL,
    received_at TIMESTAMP WITH TIME ZONE  NOT NULL DEFAULT now()
);
CREATE INDEX idx_alert_event_fingerprint ON alert_event(fingerprint);

CREATE TABLE incident (
    id               UUID PRIMARY KEY,
    fingerprint      VARCHAR(255) NOT NULL UNIQUE,
    alert_name       VARCHAR(200) NOT NULL,
    team_name        VARCHAR(100) NOT NULL,
    stf              VARCHAR(200),
    description      TEXT,
    status           VARCHAR(20)  NOT NULL DEFAULT 'OPEN',
    opened_at        TIMESTAMP WITH TIME ZONE  NOT NULL DEFAULT now(),
    acknowledged_at  TIMESTAMP WITH TIME ZONE,
    acknowledged_by  VARCHAR(200),
    resolved_at      TIMESTAMP WITH TIME ZONE
);
CREATE INDEX idx_incident_status    ON incident(status);
CREATE INDEX idx_incident_team_name ON incident(team_name);

CREATE TABLE call_attempt (
    id               UUID PRIMARY KEY,
    incident_id      UUID         NOT NULL REFERENCES incident(id) ON DELETE CASCADE,
    attempt_number   INT          NOT NULL,
    target_phone     VARCHAR(30)  NOT NULL,
    target_name      VARCHAR(200),
    provider_call_id VARCHAR(100),
    outcome          VARCHAR(20)  NOT NULL DEFAULT 'INITIATED',
    initiated_at     TIMESTAMP WITH TIME ZONE  NOT NULL DEFAULT now(),
    ended_at         TIMESTAMP WITH TIME ZONE,
    duration_seconds INT,
    dtmf_response    VARCHAR(10),
    error_message    TEXT
);
CREATE INDEX idx_call_attempt_incident_id ON call_attempt(incident_id);

CREATE TABLE suppression_rule (
    id                  UUID PRIMARY KEY,
    team_name           VARCHAR(100),
    alert_name_pattern  VARCHAR(200) NOT NULL DEFAULT '.*',
    stf_pattern         VARCHAR(200),
    reason              TEXT,
    valid_from          TIMESTAMP WITH TIME ZONE  NOT NULL DEFAULT now(),
    valid_until         TIMESTAMP WITH TIME ZONE,
    created_at          TIMESTAMP WITH TIME ZONE  NOT NULL DEFAULT now()
);
