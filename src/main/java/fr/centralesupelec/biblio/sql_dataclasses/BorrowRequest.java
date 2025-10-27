package fr.centralesupelec.biblio.sql_dataclasses;

import java.util.Date;

public record BorrowRequest(
        int id,
        Date sentDate,
        String status,
        Edition edition,
        User user
) {

    public enum StatusValues {
        RETRIEVED("approved"),
        PENDING("pending"),
        REFUSED("refused");

        private final String sqlName;
        StatusValues(String sqlName){
            this.sqlName = sqlName;
        }

        @Override
        public String toString() {
            return sqlName;
        }
    }
}
