package dao;

/**
 * Receives records one at a time while they are read from the database,
 * so no list or array is needed to hold them.
 * POLYMORPHISM: each page implements visit() its own way (table row, history line...).
 */
public interface RecordVisitor<T> {
    void visit(T record);
}
