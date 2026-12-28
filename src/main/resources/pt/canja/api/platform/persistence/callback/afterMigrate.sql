select pg_advisory_xact_lock(hashtext('canja.afterMigrate'));

grant usage on schema ${flyway:defaultSchema} to "${appRole}";
grant select, insert, update, delete on all tables in schema ${flyway:defaultSchema} to "${appRole}";
grant usage on all sequences in schema ${flyway:defaultSchema} to "${appRole}";
grant execute on all functions in schema ${flyway:defaultSchema} to "${appRole}";
revoke all on ${flyway:defaultSchema}.flyway_schema_history from "${appRole}";
revoke update, delete on platform.command_change from "${appRole}";

create or replace function platform.record_change() returns trigger
    language plpgsql
as $$
declare
    command_id text := current_setting('app.command_id', true);
    before jsonb;
    after jsonb;
    changed jsonb;
begin
    if session_user <> '${appRole}' then
        return null;
    end if;
    if command_id is null or command_id = '' then
        raise exception 'a table that belongs to an account was written outside a command';
    end if;
    if tg_op <> 'INSERT' then
        before := to_jsonb(old);
    end if;
    if tg_op <> 'DELETE' then
        after := to_jsonb(new);
    end if;
    changed := coalesce(after, before);
    insert into platform.command_change (account_id, command_id, table_name, row_id, before, after)
    values (
        case
            when changed ? 'account_id' then (changed ->> 'account_id')::uuid
            else platform.current_account()
        end,
        command_id::uuid,
        tg_table_schema || '.' || tg_table_name,
        (changed ->> 'id')::uuid,
        before,
        after
    );
    return null;
end;
$$;

do $$
declare
    t record;
begin
    for t in
        select c.relname
        from pg_class c
            join pg_namespace n on n.oid = c.relnamespace
            join pg_attribute a on a.attrelid = c.oid and a.attname = 'account_id' and not a.attisdropped
        where n.nspname = '${flyway:defaultSchema}'
            and c.relkind in ('r', 'p')
            and not exists (select from pg_policy p where p.polrelid = c.oid and p.polname = 'in_account')
    loop
        execute format('alter table %I.%I enable row level security', '${flyway:defaultSchema}', t.relname);
        execute format(
            'create policy in_account on %I.%I'
                ' using (account_id = (select platform.current_account()))'
                ' with check (account_id = (select platform.current_account()))',
            '${flyway:defaultSchema}', t.relname
        );
    end loop;
    for t in
        select c.relname
        from pg_class c
            join pg_namespace n on n.oid = c.relnamespace
            join pg_attribute a on a.attrelid = c.oid and a.attname = 'account_id' and not a.attisdropped
        where n.nspname = '${flyway:defaultSchema}'
            and c.relkind in ('r', 'p')
            and not c.relispartition
            and not (n.nspname = 'platform' and c.relname in ('command', 'command_change'))
            and not exists (select from pg_trigger g where g.tgrelid = c.oid and g.tgname = 'record_change')
    loop
        execute format(
            'create trigger record_change after insert or update or delete on %I.%I'
                ' for each row execute function platform.record_change()',
            '${flyway:defaultSchema}', t.relname
        );
    end loop;
end;
$$;
