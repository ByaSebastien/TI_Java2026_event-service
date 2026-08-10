CREATE SEQUENCE IF NOT EXISTS event__seq START WITH 1 INCREMENT BY 50;

CREATE SEQUENCE IF NOT EXISTS event_type_seq START WITH 1 INCREMENT BY 50;

CREATE SEQUENCE IF NOT EXISTS revinfo_seq START WITH 1 INCREMENT BY 50;

CREATE SEQUENCE IF NOT EXISTS ticket_seq START WITH 1 INCREMENT BY 50;

CREATE SEQUENCE IF NOT EXISTS ticket_type_seq START WITH 1 INCREMENT BY 50;

CREATE SEQUENCE IF NOT EXISTS user__seq START WITH 1 INCREMENT BY 50;

CREATE TABLE event_
(
    id                BIGINT       NOT NULL,
    created_at        TIMESTAMP(6) WITHOUT TIME ZONE,
    updated_at        TIMESTAMP(6) WITHOUT TIME ZONE,
    title             VARCHAR(100) NOT NULL,
    description       VARCHAR(500) NOT NULL,
    date              TIMESTAMP(6) WITHOUT TIME ZONE NOT NULL,
    duration          INTEGER      NOT NULL,
    image             VARCHAR(255),
    organizer         VARCHAR(255) NOT NULL,
    event_type_id     BIGINT       NOT NULL,
    formatted_address VARCHAR(255) NOT NULL,
    latitude          VARCHAR(255) NOT NULL,
    longitude         VARCHAR(255) NOT NULL,
    CONSTRAINT pk_event_ PRIMARY KEY (id)
);

CREATE TABLE event_type
(
    id         BIGINT       NOT NULL,
    created_at TIMESTAMP(6) WITHOUT TIME ZONE,
    updated_at TIMESTAMP(6) WITHOUT TIME ZONE,
    name       VARCHAR(50)  NOT NULL,
    icon       VARCHAR(255) NOT NULL,
    color      VARCHAR(255) NOT NULL,
    CONSTRAINT pk_eventtype PRIMARY KEY (id)
);

CREATE TABLE revchanges
(
    rev        BIGINT NOT NULL,
    entityname VARCHAR(255)
);

CREATE TABLE revinfo
(
    rev      BIGINT NOT NULL,
    revtstmp BIGINT,
    CONSTRAINT pk_revinfo PRIMARY KEY (rev)
);

CREATE TABLE ticket
(
    id             BIGINT NOT NULL,
    created_at     TIMESTAMP(6) WITHOUT TIME ZONE,
    updated_at     TIMESTAMP(6) WITHOUT TIME ZONE,
    event_id       BIGINT NOT NULL,
    ticket_type_id BIGINT NOT NULL,
    user_id        BIGINT,
    CONSTRAINT pk_ticket PRIMARY KEY (id)
);

CREATE TABLE ticket_type
(
    id            BIGINT       NOT NULL,
    created_at    TIMESTAMP(6) WITHOUT TIME ZONE,
    updated_at    TIMESTAMP(6) WITHOUT TIME ZONE,
    name          VARCHAR(100) NOT NULL,
    price         INTEGER      NOT NULL,
    quantity      INTEGER      NOT NULL,
    quantity_sold INTEGER      NOT NULL,
    event_id      BIGINT       NOT NULL,
    CONSTRAINT pk_tickettype PRIMARY KEY (id)
);

CREATE TABLE user_
(
    id         BIGINT NOT NULL,
    created_at TIMESTAMP(6) WITHOUT TIME ZONE,
    updated_at TIMESTAMP(6) WITHOUT TIME ZONE,
    CONSTRAINT pk_user_ PRIMARY KEY (id)
);

ALTER TABLE event_type
    ADD CONSTRAINT uc_eventtype_name UNIQUE (name);

ALTER TABLE event_
    ADD CONSTRAINT FK_EVENT__ON_EVENT_TYPE FOREIGN KEY (event_type_id) REFERENCES event_type (id);

ALTER TABLE ticket_type
    ADD CONSTRAINT FK_TICKETTYPE_ON_EVENT FOREIGN KEY (event_id) REFERENCES event_ (id);

ALTER TABLE ticket
    ADD CONSTRAINT FK_TICKET_ON_EVENT FOREIGN KEY (event_id) REFERENCES event_ (id);

ALTER TABLE ticket
    ADD CONSTRAINT FK_TICKET_ON_TICKET_TYPE FOREIGN KEY (ticket_type_id) REFERENCES ticket_type (id);

ALTER TABLE ticket
    ADD CONSTRAINT FK_TICKET_ON_USER FOREIGN KEY (user_id) REFERENCES user_ (id);

ALTER TABLE revchanges
    ADD CONSTRAINT fk_revchanges_on_default_tracking_modified_entities_changelog FOREIGN KEY (rev) REFERENCES revinfo (rev);