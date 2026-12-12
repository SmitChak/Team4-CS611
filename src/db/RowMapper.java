package db;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Interface to tell Java to convert one row in db into Java object.
 * @param <T>           A db row to be converted into object.
 */
public interface RowMapper<T> {
    T mapRow(ResultSet rs) throws SQLException;
}
