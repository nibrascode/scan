-- Nibras Scan Pro entitlements (anonymous installs, no accounts).
--
-- Lives in the shared NibrasQR Supabase project (rbnhwyvpuobdmgqjdiyj) because the free plan allows only
-- two active projects. Every object is prefixed scan_ and nothing existing is touched.
-- APPLY THROUGH THE MANAGEMENT API / SQL EDITOR (POST /v1/projects/{ref}/database/query), NOT `supabase db push`:
-- the migration history of that project belongs to Nibras QR.

create table if not exists public.scan_purchases (
  id bigint generated always as identity primary key,
  install_id text not null check (char_length(install_id) between 16 and 64),
  store text not null check (store in ('google', 'huawei')),
  product_id text not null,
  purchase_token text not null,
  order_id text,
  subscription_id text,
  -- active | expired | cancelled | refunded | pending | invalid
  status text not null,
  is_active boolean not null default false,
  expires_at timestamptz,
  auto_renewing boolean,
  sandbox boolean not null default false,
  -- server = confirmed with the store's server API; signature = only the store signature was checked
  verified_by text not null check (verified_by in ('server', 'signature')),
  raw jsonb not null default '{}'::jsonb,
  verified_at timestamptz not null default now(),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  unique (store, purchase_token)
);
create index if not exists scan_purchases_install_idx on public.scan_purchases (install_id);
create index if not exists scan_purchases_sub_idx on public.scan_purchases (subscription_id) where subscription_id is not null;

create table if not exists public.scan_notifications (
  id bigint generated always as identity primary key,
  store text not null,
  event_type text,
  notification_type integer,
  purchase_token text,
  product_id text,
  result text,
  payload jsonb,
  received_at timestamptz not null default now()
);

-- Only the Edge Functions (service role) read or write these tables.
alter table public.scan_purchases enable row level security;
alter table public.scan_notifications enable row level security;
revoke all on public.scan_purchases from anon, authenticated;
revoke all on public.scan_notifications from anon, authenticated;

create or replace function public.scan_pro_state(p_install_id text, out is_pro boolean, out expires_at timestamptz)
returns record
language sql
stable
security definer
set search_path = ''
as $$
  select count(*) > 0, max(sp.expires_at)
    from public.scan_purchases sp
   where sp.install_id = p_install_id
     and sp.is_active
     and (sp.expires_at is null or sp.expires_at > now());
$$;
revoke all on function public.scan_pro_state(text) from public, anon, authenticated;
grant execute on function public.scan_pro_state(text) to service_role;

-- Restore on a new install: the token (not the install id) identifies the subscription.
-- scan-verify moves a token to the new install id when the store confirms it is still owned.
