--
-- SyncTeam API Database Schema
-- Extracted from existing database and optimized for Docker deployment
--

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Create syncteam schema
--
CREATE SCHEMA IF NOT EXISTS syncteam;
ALTER SCHEMA syncteam OWNER TO devadmin;

--
-- Set search path to syncteam
--
SET search_path TO syncteam;

--
-- Function to automatically update team member count
--
CREATE OR REPLACE FUNCTION syncteam.update_team_member_count() 
RETURNS trigger
LANGUAGE plpgsql
AS $$
BEGIN
    IF TG_OP = 'INSERT' AND NEW.status = 'joined' THEN
        UPDATE teams
        SET current_members = current_members + 1,
            updated_at = CURRENT_TIMESTAMP
        WHERE team_id = NEW.team_id;
    ELSIF TG_OP = 'DELETE' AND OLD.status = 'joined' THEN
        UPDATE teams
        SET current_members = current_members - 1,
            updated_at = CURRENT_TIMESTAMP
        WHERE team_id = OLD.team_id;
    ELSIF TG_OP = 'UPDATE' THEN
        IF OLD.status = 'joined' AND NEW.status != 'joined' THEN
            UPDATE teams
            SET current_members = current_members - 1,
                updated_at = CURRENT_TIMESTAMP
            WHERE team_id = NEW.team_id;
        ELSIF OLD.status != 'joined' AND NEW.status = 'joined' THEN
            UPDATE teams
            SET current_members = current_members + 1,
                updated_at = CURRENT_TIMESTAMP
            WHERE team_id = NEW.team_id;
        END IF;
    END IF;

    RETURN COALESCE(NEW, OLD);
END;
$$;

ALTER FUNCTION syncteam.update_team_member_count() OWNER TO devadmin;

--
-- Users table
--
CREATE TABLE IF NOT EXISTS syncteam.users (
    user_id character varying(37) NOT NULL,
    first_name character varying(100) NOT NULL,
    last_name character varying(100) NOT NULL,
    username character varying(100) NOT NULL,
    password character varying(500) NOT NULL,
    email character varying(255) NOT NULL,
    created_at timestamp with time zone DEFAULT now(),
    updated_at timestamp with time zone,
    is_verified boolean DEFAULT false NOT NULL,
    
    -- Constraints
    CONSTRAINT users_pk PRIMARY KEY (user_id),
    CONSTRAINT username_unique UNIQUE (username),
    CONSTRAINT email_unique UNIQUE (email)
);

ALTER TABLE syncteam.users OWNER TO devadmin;

--
-- Profiles table
--
CREATE TABLE IF NOT EXISTS syncteam.profiles (
    profile_id character varying(255) NOT NULL,
    bio text NOT NULL,
    role character varying(100) NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    profile_image_url text,
    
    -- Constraints
    CONSTRAINT profiles_pkey PRIMARY KEY (profile_id),
    CONSTRAINT profiles_bio_check CHECK ((length(bio) <= 1000)),
    CONSTRAINT profiles_profile_id_fkey FOREIGN KEY (profile_id) 
        REFERENCES syncteam.users(user_id) ON DELETE CASCADE
);

ALTER TABLE syncteam.profiles OWNER TO devadmin;

--
-- Teams table
--
CREATE TABLE IF NOT EXISTS syncteam.teams (
    team_id character varying(255) NOT NULL,
    team_name character varying(100) NOT NULL,
    description text NOT NULL,
    current_members integer DEFAULT 1 NOT NULL,
    max_members integer NOT NULL,
    recruitment_status character varying(20) DEFAULT 'recruiting'::character varying NOT NULL,
    owner_id character varying(255) NOT NULL,
    tags text,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    
    -- Constraints
    CONSTRAINT teams_pkey PRIMARY KEY (team_id),
    CONSTRAINT teams_description_check CHECK ((length(description) <= 2000)),
    CONSTRAINT teams_max_members_check CHECK ((max_members > 0)),
    CONSTRAINT teams_recruitment_status_check CHECK (
        (recruitment_status)::text = ANY (
            (ARRAY['recruiting'::character varying, 'ongoing'::character varying, 'closed'::character varying])::text[]
        )
    ),
    CONSTRAINT teams_owner_id_fkey FOREIGN KEY (owner_id) 
        REFERENCES syncteam.users(user_id) ON DELETE CASCADE
);

ALTER TABLE syncteam.teams OWNER TO devadmin;

--
-- Team members table (junction table)
--
CREATE TABLE IF NOT EXISTS syncteam.team_members (
    team_id character varying(255) NOT NULL,
    user_id character varying(255) NOT NULL,
    status character varying(20) NOT NULL,
    joined_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    
    -- Constraints
    CONSTRAINT team_members_pkey PRIMARY KEY (team_id, user_id),
    CONSTRAINT team_members_status_check CHECK (
        (status)::text = ANY (
            (ARRAY['joined'::character varying, 'requested'::character varying, 'rejected'::character varying])::text[]
        )
    ),
    CONSTRAINT team_members_team_id_fkey FOREIGN KEY (team_id) 
        REFERENCES syncteam.teams(team_id) ON DELETE CASCADE,
    CONSTRAINT team_members_user_id_fkey FOREIGN KEY (user_id) 
        REFERENCES syncteam.users(user_id) ON DELETE CASCADE
);

ALTER TABLE syncteam.team_members OWNER TO devadmin;

--
-- Create indexes for optimal performance
--
CREATE INDEX IF NOT EXISTS idx_team_members_status ON syncteam.team_members USING btree (status);
CREATE INDEX IF NOT EXISTS idx_team_members_team_status ON syncteam.team_members USING btree (team_id, status);
CREATE INDEX IF NOT EXISTS idx_team_members_user_id ON syncteam.team_members USING btree (user_id);
CREATE INDEX IF NOT EXISTS idx_teams_created_at ON syncteam.teams USING btree (created_at DESC);
CREATE INDEX IF NOT EXISTS idx_teams_owner_id ON syncteam.teams USING btree (owner_id);
CREATE INDEX IF NOT EXISTS idx_teams_recruitment_status ON syncteam.teams USING btree (recruitment_status);

--
-- Create trigger for automatic team member count updates
--
DROP TRIGGER IF EXISTS trigger_update_team_member_count ON syncteam.team_members;
CREATE TRIGGER trigger_update_team_member_count 
    AFTER INSERT OR DELETE OR UPDATE ON syncteam.team_members 
    FOR EACH ROW EXECUTE FUNCTION syncteam.update_team_member_count();

--
-- Grant permissions
--
GRANT ALL PRIVILEGES ON SCHEMA syncteam TO devadmin;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA syncteam TO devadmin;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA syncteam TO devadmin;
GRANT ALL PRIVILEGES ON ALL FUNCTIONS IN SCHEMA syncteam TO devadmin;

--
-- Success message
--
DO $$
BEGIN
    RAISE NOTICE 'SyncTeam database schema initialized successfully!';
    RAISE NOTICE 'Schema: syncteam';
    RAISE NOTICE 'Tables: users, profiles, teams, team_members';
    RAISE NOTICE 'Triggers: automatic team member count update';
END $$;