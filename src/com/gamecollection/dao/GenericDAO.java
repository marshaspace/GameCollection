package com.gamecollection.dao;

import java.util.List;

public interface GenericDAO<T> {
    boolean insert(T data);
    boolean update(T data);
    boolean delete(int id);
    T findById(int id);
    List<T> findAll();
}