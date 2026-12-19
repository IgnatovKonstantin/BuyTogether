CREATE INDEX idx_group_member ON group_member(group_id);
CREATE INDEX idx_shopping_event_group ON shopping_event(group_id);
CREATE INDEX idx_shopping_item_list ON shopping_item(list_id);
CREATE INDEX idx_shopping_active ON shopping_item(assignee_id) WHERE status = 'IN_PROGRESS';
