package com.library.service;

import com.library.entity.Book;
import com.library.enums.BookType;
import com.library.storage.DataStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookService {

    @Autowired
    private DataStorage dataStorage;

    @PostConstruct
    public void init() {
        Book book1 = new Book();
        book1.setId(dataStorage.bookIdGenerator.getAndIncrement());
        book1.setIsbn("9787111544937");
        book1.setTitle("Java编程思想");
        book1.setAuthor("Bruce Eckel");
        book1.setType(BookType.HOT);
        book1.setTotalStock(2);
        book1.setAvailableStock(2);
        dataStorage.bookMap.put(book1.getId(), book1);

        Book book2 = new Book();
        book2.setId(dataStorage.bookIdGenerator.getAndIncrement());
        book2.setIsbn("9787115428028");
        book2.setTitle("深入理解Java虚拟机");
        book2.setAuthor("周志明");
        book2.setType(BookType.HOT);
        book2.setTotalStock(3);
        book2.setAvailableStock(3);
        dataStorage.bookMap.put(book2.getId(), book2);

        Book book3 = new Book();
        book3.setId(dataStorage.bookIdGenerator.getAndIncrement());
        book3.setIsbn("9787111213826");
        book3.setTitle("设计模式");
        book3.setAuthor("GoF");
        book3.setType(BookType.NORMAL);
        book3.setTotalStock(5);
        book3.setAvailableStock(5);
        dataStorage.bookMap.put(book3.getId(), book3);

        Book book4 = new Book();
        book4.setId(dataStorage.bookIdGenerator.getAndIncrement());
        book4.setIsbn("9787115353511");
        book4.setTitle("代码整洁之道");
        book4.setAuthor("Robert C. Martin");
        book4.setType(BookType.NORMAL);
        book4.setTotalStock(4);
        book4.setAvailableStock(4);
        dataStorage.bookMap.put(book4.getId(), book4);
    }

    public List<Book> getAllBooks() {
        return dataStorage.bookMap.values().stream().collect(Collectors.toList());
    }

    public Book getBookById(Long id) {
        return dataStorage.bookMap.get(id);
    }

    public Book createBook(Book book) {
        book.setId(dataStorage.bookIdGenerator.getAndIncrement());
        book.setAvailableStock(book.getTotalStock());
        dataStorage.bookMap.put(book.getId(), book);
        return book;
    }

    public boolean decreaseStock(Long bookId) {
        Book book = dataStorage.bookMap.get(bookId);
        if (book != null && book.getAvailableStock() > 0) {
            book.setAvailableStock(book.getAvailableStock() - 1);
            return true;
        }
        return false;
    }

    public void increaseStock(Long bookId) {
        Book book = dataStorage.bookMap.get(bookId);
        if (book != null) {
            book.setAvailableStock(book.getAvailableStock() + 1);
        }
    }
}
