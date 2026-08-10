-- Insert default event types
INSERT INTO event_type (id, created_at, updated_at, name, icon, color)
VALUES
    (nextval('event_type_seq'), NOW(), NOW(), 'Tournois', '★', '#FF6B6B'),
    (nextval('event_type_seq'), NOW(), NOW(), 'Picnic', '♣', '#4ECDC4'),
    (nextval('event_type_seq'), NOW(), NOW(), 'Conference', '♪', '#45B7D1')
    ON CONFLICT (name) DO NOTHING;