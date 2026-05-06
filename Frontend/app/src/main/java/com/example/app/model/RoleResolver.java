package com.example.app.model;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Parcel;
import android.os.Parcelable;

import com.android.volley.Response;
import com.example.app.network.APIHandler;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class RoleResolver {

    public enum OrgRole { MEMBER, STAFF, ORGANIZER }

    private RoleResolver() {}

    public static boolean isAdmin(SharedPreferences auth) {
        if (auth == null) return false;
        return "ADMIN".equalsIgnoreCase(auth.getString("role", "USER"));
    }

    public static OrgRole resolveOrgRoleFromCreator(int userId, JSONObject org) {
        if (org == null) return OrgRole.MEMBER;
        JSONObject creator = org.optJSONObject("creator");
        if (creator != null && creator.optInt("id", -1) == userId) {
            return OrgRole.ORGANIZER;
        }
        return OrgRole.MEMBER;
    }

    public static OrgRole resolveOrgRoleFromRolesArray(int userId, JSONArray rolesArr) {
        if (rolesArr == null) return OrgRole.MEMBER;
        for (int i = 0; i < rolesArr.length(); i++) {
            JSONObject entry = rolesArr.optJSONObject(i);
            if (entry == null) continue;
            JSONObject user = entry.optJSONObject("user");
            int entryUserId = user != null ? user.optInt("id", -1) : -1;
            if (entryUserId != userId) continue;

            String roleStr = entry.optString("role", "MEMBER").toUpperCase();
            switch (roleStr) {
                case "ORGANIZER": return OrgRole.ORGANIZER;
                case "STAFF":     return OrgRole.STAFF;
                default:          return OrgRole.MEMBER;
            }
        }
        return OrgRole.MEMBER;
    }

    public static boolean canManageOrg(OrgRole role, boolean admin) {
        return admin || role == OrgRole.ORGANIZER;
    }

    public static boolean canCreateOrgEvent(OrgRole role, boolean admin) {
        return admin || role == OrgRole.ORGANIZER || role == OrgRole.STAFF;
    }

    public interface EligibleOrgsCallback {
        void onResult(List<OrgRef> eligible);
    }

    /**
     * Fetches all orgs and resolves each one's role for the given user.
     * Orgs where the user is STAFF or ORGANIZER are returned. Admins get every org.
     * Fan-out: 1 call to /organizations + N calls to /organizations/{id}/roles.
     */
    public static void fetchEligibleOrgs(Context context, int userId, boolean admin,
                                         EligibleOrgsCallback cb) {
        APIHandler api = new APIHandler(context);
        api.getOrganizations(orgs -> {
            List<OrgRef> eligible = new ArrayList<>();
            int total = orgs.length();
            if (total == 0) {
                cb.onResult(eligible);
                return;
            }
            int[] remaining = { total };

            for (int i = 0; i < total; i++) {
                JSONObject org = orgs.optJSONObject(i);
                if (org == null) {
                    if (--remaining[0] == 0) cb.onResult(eligible);
                    continue;
                }

                long orgId = org.optLong("id", -1);
                String orgName = org.optString("name", "");
                OrgRole creatorRole = resolveOrgRoleFromCreator(userId, org);

                if (admin || creatorRole == OrgRole.ORGANIZER) {
                    synchronized (eligible) { eligible.add(new OrgRef(orgId, orgName)); }
                    if (--remaining[0] == 0) cb.onResult(eligible);
                    continue;
                }

                api.getOrganizationRoles(orgId,
                        (Response.Listener<JSONArray>) rolesArr -> {
                            OrgRole role = resolveOrgRoleFromRolesArray(userId, rolesArr);
                            if (role == OrgRole.STAFF || role == OrgRole.ORGANIZER) {
                                synchronized (eligible) { eligible.add(new OrgRef(orgId, orgName)); }
                            }
                            if (--remaining[0] == 0) cb.onResult(eligible);
                        },
                        err -> {
                            if (--remaining[0] == 0) cb.onResult(eligible);
                        });
            }
        }, err -> cb.onResult(new ArrayList<>()));
    }

    public static final class OrgRef implements Parcelable {
        public final long id;
        public final String name;

        public OrgRef(long id, String name) {
            this.id = id;
            this.name = name == null ? "" : name;
        }

        protected OrgRef(Parcel in) {
            id = in.readLong();
            name = in.readString();
        }

        @Override public int describeContents() { return 0; }

        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeLong(id);
            dest.writeString(name);
        }

        public static final Creator<OrgRef> CREATOR = new Creator<OrgRef>() {
            @Override public OrgRef createFromParcel(Parcel in) { return new OrgRef(in); }
            @Override public OrgRef[] newArray(int size) { return new OrgRef[size]; }
        };
    }
}
