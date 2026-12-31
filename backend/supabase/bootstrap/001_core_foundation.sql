-- NOVA MOBILE cloud foundation — PostgreSQL/Supabase-compatible bootstrap
-- Apply only to a dedicated NOVA MOBILE project after account and cost approval.
-- Never apply to NOVA HOSPITAL ERP or another NOVA project.

begin;

create schema if not exists nova_private;
revoke all on schema nova_private from public, anon, authenticated;

create table if not exists public.nova_countries (
  id uuid primary key default gen_random_uuid(),
  iso2 char(2) not null unique,
  iso3 char(3) not null unique,
  name text not null,
  default_locale text not null default 'en',
  default_currency char(3),
  timezone text not null default 'UTC',
  is_active boolean not null default true,
  created_at timestamptz not null default now()
);

create table if not exists public.nova_regions (
  id uuid primary key default gen_random_uuid(),
  country_id uuid not null references public.nova_countries(id),
  code text not null,
  name text not null,
  parent_region_id uuid references public.nova_regions(id),
  level text not null check (level in ('province','state','district','municipality','other')),
  is_active boolean not null default true,
  created_at timestamptz not null default now(),
  unique(country_id, code)
);

create table if not exists public.nova_organisations (
  id uuid primary key default gen_random_uuid(),
  country_id uuid not null references public.nova_countries(id),
  region_id uuid references public.nova_regions(id),
  legal_name text not null,
  display_name text not null,
  slug text not null unique,
  status text not null default 'pending' check (status in ('pending','active','suspended','closed')),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.nova_branches (
  id uuid primary key default gen_random_uuid(),
  organisation_id uuid not null references public.nova_organisations(id) on delete restrict,
  region_id uuid references public.nova_regions(id),
  name text not null,
  code text not null,
  status text not null default 'active' check (status in ('active','suspended','closed')),
  created_at timestamptz not null default now(),
  unique(organisation_id, code)
);

create table if not exists public.nova_profiles (
  user_id uuid primary key references auth.users(id) on delete cascade,
  display_name text,
  preferred_locale text not null default 'en',
  timezone text not null default 'UTC',
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.nova_org_memberships (
  id uuid primary key default gen_random_uuid(),
  organisation_id uuid not null references public.nova_organisations(id) on delete cascade,
  user_id uuid not null references auth.users(id) on delete cascade,
  role text not null check (role in ('organisation_admin','branch_manager','support_operator','end_user')),
  branch_id uuid references public.nova_branches(id) on delete set null,
  status text not null default 'invited' check (status in ('invited','active','suspended','revoked')),
  created_at timestamptz not null default now(),
  unique(organisation_id, user_id, role)
);

create table if not exists public.nova_region_admin_assignments (
  id uuid primary key default gen_random_uuid(),
  country_id uuid not null references public.nova_countries(id),
  region_id uuid references public.nova_regions(id),
  user_id uuid not null references auth.users(id) on delete cascade,
  role text not null check (role in ('country_admin','regional_admin')),
  status text not null default 'active' check (status in ('active','suspended','revoked')),
  created_at timestamptz not null default now(),
  unique(user_id, country_id, region_id, role)
);

create table if not exists public.nova_platform_admins (
  user_id uuid primary key references auth.users(id) on delete cascade,
  role text not null check (role in ('platform_ceo','platform_security_admin','platform_operations_admin')),
  status text not null default 'active' check (status in ('active','suspended','revoked')),
  created_at timestamptz not null default now()
);

create table if not exists public.nova_devices (
  id uuid primary key default gen_random_uuid(),
  organisation_id uuid references public.nova_organisations(id) on delete restrict,
  branch_id uuid references public.nova_branches(id) on delete set null,
  owner_user_id uuid references auth.users(id) on delete set null,
  device_public_id text not null unique,
  platform text not null default 'android' check (platform in ('android','ios','wear_os','other')),
  app_version text,
  country_id uuid references public.nova_countries(id),
  status text not null default 'registered' check (status in ('registered','active','lost','locked','retired')),
  last_seen_at timestamptz,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.nova_audit_events (
  id bigint generated always as identity primary key,
  actor_user_id uuid references auth.users(id) on delete set null,
  organisation_id uuid references public.nova_organisations(id) on delete set null,
  country_id uuid references public.nova_countries(id) on delete set null,
  region_id uuid references public.nova_regions(id) on delete set null,
  event_type text not null,
  resource_type text not null,
  resource_id text,
  outcome text not null check (outcome in ('success','denied','failed','pending')),
  correlation_id uuid,
  metadata jsonb not null default '{}'::jsonb,
  created_at timestamptz not null default now()
);

create index if not exists nova_regions_country_idx on public.nova_regions(country_id);
create index if not exists nova_orgs_country_region_idx on public.nova_organisations(country_id, region_id);
create index if not exists nova_memberships_user_status_idx on public.nova_org_memberships(user_id, status);
create index if not exists nova_memberships_org_status_idx on public.nova_org_memberships(organisation_id, status);
create index if not exists nova_region_admin_user_status_idx on public.nova_region_admin_assignments(user_id, status);
create index if not exists nova_devices_org_status_idx on public.nova_devices(organisation_id, status);
create index if not exists nova_devices_owner_idx on public.nova_devices(owner_user_id);
create index if not exists nova_audit_org_created_idx on public.nova_audit_events(organisation_id, created_at desc);
create index if not exists nova_audit_region_created_idx on public.nova_audit_events(country_id, region_id, created_at desc);

alter table public.nova_countries enable row level security;
alter table public.nova_regions enable row level security;
alter table public.nova_organisations enable row level security;
alter table public.nova_branches enable row level security;
alter table public.nova_profiles enable row level security;
alter table public.nova_org_memberships enable row level security;
alter table public.nova_region_admin_assignments enable row level security;
alter table public.nova_platform_admins enable row level security;
alter table public.nova_devices enable row level security;
alter table public.nova_audit_events enable row level security;

-- Least-privilege grants. RLS further limits which rows each user can see.
revoke all on table
  public.nova_countries, public.nova_regions, public.nova_organisations,
  public.nova_branches, public.nova_profiles, public.nova_org_memberships,
  public.nova_region_admin_assignments, public.nova_platform_admins,
  public.nova_devices, public.nova_audit_events
from anon, authenticated;

grant select on public.nova_countries, public.nova_regions to authenticated;
grant select on public.nova_organisations, public.nova_branches to authenticated;
grant select, update on public.nova_profiles to authenticated;
grant select on public.nova_org_memberships, public.nova_region_admin_assignments,
  public.nova_platform_admins, public.nova_devices, public.nova_audit_events to authenticated;

-- Signed-in users may read active geography. No anonymous access.
create policy nova_countries_read_authenticated on public.nova_countries
for select to authenticated using (is_active);
create policy nova_regions_read_authenticated on public.nova_regions
for select to authenticated using (is_active);

-- A user can read their own profile and membership/assignment records only.
create policy nova_profiles_self_read on public.nova_profiles
for select to authenticated using (user_id = (select auth.uid()));
create policy nova_profiles_self_update on public.nova_profiles
for update to authenticated using (user_id = (select auth.uid()))
with check (user_id = (select auth.uid()));

create policy nova_memberships_self_read on public.nova_org_memberships
for select to authenticated using (user_id = (select auth.uid()));
create policy nova_region_assignments_self_read on public.nova_region_admin_assignments
for select to authenticated using (user_id = (select auth.uid()));
create policy nova_platform_admin_self_read on public.nova_platform_admins
for select to authenticated using (user_id = (select auth.uid()));

-- Organisation-scoped reads: membership is checked server-side through RLS.
create policy nova_org_member_read on public.nova_organisations
for select to authenticated using (
  exists (
    select 1 from public.nova_org_memberships m
    where m.organisation_id = nova_organisations.id
      and m.user_id = (select auth.uid()) and m.status = 'active'
  )
  or exists (
    select 1 from public.nova_platform_admins p
    where p.user_id = (select auth.uid()) and p.status = 'active'
  )
  or exists (
    select 1 from public.nova_region_admin_assignments ra
    where ra.user_id = (select auth.uid()) and ra.status = 'active'
      and ra.country_id = nova_organisations.country_id
      and (ra.role = 'country_admin' or ra.region_id = nova_organisations.region_id)
  )
);

create policy nova_branch_member_read on public.nova_branches
for select to authenticated using (
  exists (
    select 1 from public.nova_org_memberships m
    where m.organisation_id = nova_branches.organisation_id
      and m.user_id = (select auth.uid()) and m.status = 'active'
      and (m.branch_id is null or m.branch_id = nova_branches.id)
  )
  or exists (
    select 1 from public.nova_platform_admins p
    where p.user_id = (select auth.uid()) and p.status = 'active'
  )
  or exists (
    select 1 from public.nova_region_admin_assignments ra
    join public.nova_organisations o on o.id = nova_branches.organisation_id
    where ra.user_id = (select auth.uid()) and ra.status = 'active'
      and ra.country_id = o.country_id
      and (ra.role = 'country_admin' or ra.region_id = nova_branches.region_id)
  )
);

create policy nova_devices_owner_or_org_read on public.nova_devices
for select to authenticated using (
  owner_user_id = (select auth.uid())
  or exists (
    select 1 from public.nova_org_memberships m
    where m.organisation_id = nova_devices.organisation_id
      and m.user_id = (select auth.uid()) and m.status = 'active'
      and (m.branch_id is null or m.branch_id = nova_devices.branch_id)
  )
  or exists (
    select 1 from public.nova_platform_admins p
    where p.user_id = (select auth.uid()) and p.status = 'active'
  )
  or exists (
    select 1 from public.nova_region_admin_assignments ra
    where ra.user_id = (select auth.uid()) and ra.status = 'active'
      and ra.country_id = nova_devices.country_id
      and (ra.role = 'country_admin' or ra.region_id = (
        select o.region_id from public.nova_organisations o where o.id = nova_devices.organisation_id
      ))
  )
);

-- Audit events are read-only to clients. CEO and assigned regional administrators
-- can view scoped metadata; sensitive payloads must never be put in metadata.
create policy nova_audit_platform_read on public.nova_audit_events
for select to authenticated using (
  exists (select 1 from public.nova_platform_admins p
    where p.user_id = (select auth.uid()) and p.status = 'active')
  or exists (select 1 from public.nova_region_admin_assignments ra
    where ra.user_id = (select auth.uid()) and ra.status = 'active'
      and ra.country_id = nova_audit_events.country_id
      and (ra.role = 'country_admin' or ra.region_id = nova_audit_events.region_id))
);

-- Deliberately no client INSERT/UPDATE/DELETE policies for memberships,
-- region assignments, platform roles, devices or audit events. Trusted API
-- services must perform privileged mutations after strong authorization.

commit;
