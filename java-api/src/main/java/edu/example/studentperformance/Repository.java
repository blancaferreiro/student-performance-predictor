
package edu.example.studentperformance;

import java.util.List;

public interface Repository<T, ID> {

    T create(T entity);

    T findById(ID id);

    List<T> findAll();

    T update(ID id, T entity);

    boolean delete(ID id);
}
