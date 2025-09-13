package com.assigment.library_management_system.repository;

import com.assigment.library_management_system.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Book entities.
 *
 * Provides data access operations for book management.
 */
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    /**
     * Finds all books with the given ISBN number.
     * Multiple copies of the same book (same ISBN) can exist.
     *
     * @param isbn the ISBN number
     * @return list of books with the given ISBN
     */
    List<Book> findByIsbn(String isbn);

    /**
     * Finds all available books (not currently borrowed).
     *
     * @return list of available books
     */
    List<Book> findByIsAvailableTrue();

    /**
     * Finds all currently borrowed books.
     *
     * @return list of borrowed books
     */
    List<Book> findByIsAvailableFalse();

    /**
     * Finds books by title (case-insensitive partial match).
     *
     * @param title the title or partial title to search for
     * @return list of books matching the title
     */
    @Query("SELECT b FROM Book b WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :title, '%'))")
    List<Book> findByTitleContainingIgnoreCase(@Param("title") String title);

    /**
     * Finds books by author (case-insensitive partial match).
     *
     * @param author the author or partial author name to search for
     * @return list of books by the author
     */
    @Query("SELECT b FROM Book b WHERE LOWER(b.author) LIKE LOWER(CONCAT('%', :author, '%'))")
    List<Book> findByAuthorContainingIgnoreCase(@Param("author") String author);

    /**
     * Finds available books with the given ISBN.
     *
     * @param isbn the ISBN number
     * @return list of available books with the given ISBN
     */
    List<Book> findByIsbnAndIsAvailableTrue(String isbn);

    /**
     * Counts the total number of books with the given ISBN.
     *
     * @param isbn the ISBN number
     * @return count of books with the given ISBN
     */
    long countByIsbn(String isbn);

    /**
     * Counts the available books with the given ISBN.
     *
     * @param isbn the ISBN number
     * @return count of available books with the given ISBN
     */
    long countByIsbnAndIsAvailableTrue(String isbn);
}
