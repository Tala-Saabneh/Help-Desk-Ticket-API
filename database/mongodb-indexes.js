// Indexes for ticket activities
db.ticket_activities.createIndex(
    { ticketId: 1, createdAt: 1 },
    { name: "idx_activity_ticket_created" }
);

db.ticket_activities.createIndex(
    { ticketId: 1, activityType: 1 },
    { name: "idx_activity_ticket_type" }
);

// Indexes for ticket comments
db.ticket_comments.createIndex(
    { ticketId: 1, createdAt: 1 },
    { name: "idx_comment_ticket_created" }
);