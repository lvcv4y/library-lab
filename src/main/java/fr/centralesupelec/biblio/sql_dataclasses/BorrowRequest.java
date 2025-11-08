package fr.centralesupelec.biblio.sql_dataclasses;

import java.util.Date;

public record BorrowRequest(
        Integer id,
        Date sentDate,
        String status, // TODO change to enum values
        Edition edition,
        User user
) implements Identifiable<Integer> {

    public enum StatusValues {
        RETRIEVED("approved"),
        PENDING("pending"),
        CANCELLED("cancelled"),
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
