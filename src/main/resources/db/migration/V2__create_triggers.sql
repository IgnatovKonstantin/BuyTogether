CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    NEW.update_at := statement_timestamp();
    RETURN NEW;
END;
$$;

CREATE TRIGGER trg_shopping_item_updated_at
BEFORE UPDATE ON shopping_item
FOR EACH ROW EXECUTE FUNCTION set_updated_at();
