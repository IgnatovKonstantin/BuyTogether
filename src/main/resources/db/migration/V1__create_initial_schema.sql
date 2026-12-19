CREATE TABLE app_user (
    user_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email text NOT NULL UNIQUE CHECK(email ~ '^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$'),
    password_hash varchar(255) NOT NULL,
    display_name varchar(100) NOT NULL CHECK(btrim(display_name) <> ''),
    created_at timestamptz NOT NULL DEFAULT NOW()
);

CREATE TABLE shopping_group (
    group_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    owner_id bigint NOT NULL REFERENCES app_user(user_id) ON DELETE RESTRICT,
    invite_code varchar(100) NOT NULL UNIQUE CHECK (btrim(invite_code) <> ''),
    name varchar(100) NOT NULL CHECK(btrim(name) <> ''),
    description text,
    created_at timestamptz NOT NULL DEFAULT NOW()
);

CREATE TABLE group_member (  
    user_id bigint NOT NULL REFERENCES app_user(user_id) ON DELETE CASCADE,
    group_id bigint NOT NULL REFERENCES shopping_group(group_id) ON DELETE CASCADE,
    joined_at timestamptz NOT NULL DEFAULT NOW(),

    PRIMARY KEY (user_id, group_id)
);

CREATE TABLE shopping_event (
    event_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    group_id bigint NOT NULL REFERENCES shopping_group(group_id) ON DELETE CASCADE,
    created_by bigint NOT NULL REFERENCES app_user(user_id) ON DELETE RESTRICT,
    name varchar(100) NOT NULL CHECK(btrim(name) <> ''),
    description text,
    created_at timestamptz NOT NULL DEFAULT NOW(),
    event_at timestamptz NOT NULL CHECK (event_at >= created_at)
);

CREATE TABLE shopping_list(
    list_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    event_id bigint NOT NULL REFERENCES shopping_event(event_id) ON DELETE CASCADE,
    name varchar(100) NOT NULL CHECK(btrim(name) <> ''),
    created_at timestamptz NOT NULL DEFAULT NOW(),

    UNIQUE(event_id, name)
);

CREATE TABLE shopping_item (
    item_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    list_id bigint NOT NULL REFERENCES shopping_list(list_id) ON DELETE CASCADE,
    created_by bigint NOT NULL REFERENCES app_user(user_id) ON DELETE RESTRICT,
    assignee_id bigint REFERENCES app_user(user_id) ON DELETE RESTRICT,
    name varchar(100) NOT NULL CHECK (btrim(name) <> ''),
    quantity numeric(12, 2) NOT NULL CHECK (quantity > 0),
    unit text NOT NULL CHECK (unit in ('KG', 'GRAM', 'LITER', 'MILLILITER', 'PIECE', 'PACK', 'BOTTLE', 'METER', 'OTHER')),
    comment text,
    status text NOT NULL DEFAULT 'FREE' CHECK (status IN ('FREE', 'IN_PROGRESS', 'BOUGHT')),
    version bigint NOT NULL DEFAULT 0 CHECK (version >= 0),
    created_at timestamptz NOT NULL DEFAULT NOW(),
    updated_at timestamptz NOT NULL DEFAULT NOW() CHECK (updated_at >= created_at),

    CONSTRAINT check_item_assignment 
        CHECK ((status = 'FREE' AND assignee_id IS NULL) OR (status IN ('IN_PROGRESS', 'BOUGHT') AND assignee_id IS NOT NULL))
);

CREATE TABLE activity_record (
    activity_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    event_id bigint NOT NULL REFERENCES shopping_event(event_id) ON DELETE CASCADE,
    list_id bigint NOT NULL,
    list_name varchar(100) NOT NULL,
    item_id bigint,
    item_name varchar(100),
    actor_id bigint NOT NULL,
    actor_name varchar(100) NOT NULL CHECK(btrim(actor_name) <> ''),
    action_type text NOT NULL CHECK (action_type IN ('LIST_CREATED', 'LIST_UPDATED', 'LIST_DELETED', 'ITEM_CREATED', 'ITEM_UPDATED', 'ITEM_DELETED', 'ITEM_TAKEN', 'ITEM_ASSIGNED', 'ITEM_UNASSIGNED', 'ITEM_DECLINED', 'ITEM_BOUGHT')),
    old_data jsonb,
    new_data jsonb,
    operation_id uuid NOT NULL,
    created_at timestamptz NOT NULL DEFAULT NOW(),

    CONSTRAINT check_item 
        CHECK ((action_type IN ('LIST_CREATED', 'LIST_UPDATED', 'LIST_DELETED') AND item_id IS NULL AND item_name IS NULL)
            OR (action_type IN ('ITEM_CREATED', 'ITEM_UPDATED', 'ITEM_DELETED', 'ITEM_TAKEN', 'ITEM_ASSIGNED', 'ITEM_UNASSIGNED', 'ITEM_DECLINED', 'ITEM_BOUGHT') AND item_id IS NOT NULL AND item_name IS NOT NULL))
);