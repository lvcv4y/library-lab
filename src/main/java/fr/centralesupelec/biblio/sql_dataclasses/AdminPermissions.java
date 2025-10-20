package fr.centralesupelec.biblio.sql_dataclasses;

public enum AdminPermissions {
    SUPER_ADMIN(1), MODERATOR(2);

    private final int id;
    AdminPermissions(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public static AdminPermissions getFromId(int id){
        for(AdminPermissions permission : AdminPermissions.values()){
            if(permission.getId() == id){
                return permission;
            }
        }

        return null;
    }
}
