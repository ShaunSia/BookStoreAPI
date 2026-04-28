package com.example;

import lombok.Data;

import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToMany;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/books")
public class BookController {

    @Autowired
    private BookRepository bookRepository;

    @Entity
    public class Book {
        @Id
        private String isbn; 
        private String title; 
        private int year; 
        private double price; 
        private String genre; 

        @ManyToMany(cascade = CascadeType.ALL)
        private List<Author> authors; 
        
        public String getTitle() {
            return title;
        }
        public void setTitle(String title) {
            this.title = title;
        }
        
        public int getYear() {
            return year;
        }
        public void setYear(int year) {
            this.year = year;
        }
        
        public double getPrice() {
            return price;
        }
        public void setPrice(double price) {
            this.price = price;
        }

        public String getGenre() {
            return genre;
        }
        public void setGenre(String genre) {
            this.genre = genre;
        }

    }

    @Entity
    public class Author {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        private String name; 
        private String birthday;

        public String getName() {
            return name;
        }
        public void setName(String name) {
            this.name = name;
        }

        public String getBirthday() {
            return birthday;
        }
        public void setBirthday(String birthday) {
            this.birthday = birthday;
        } 
    }

    @Repository
    public interface BookRepository extends JpaRepository<Book, String> {
        Book findById(String isbn);
        List<Book> findByTitleAndAuthors_Name(String title, String authorName);
        List<Book> findByTitle(String title);
        List<Book> findByAuthors_Name(String authorName);
        Book deleteById(String isbn);
    }

    @PostMapping 
    public ResponseEntity<Book> addBook(@RequestBody Book book) {
        return new ResponseEntity<>(bookRepository.save(book), HttpStatus.CREATED);
    }

    @PutMapping("/{isbn}") 
    public ResponseEntity<Book> updateBook(@PathVariable String isbn, @RequestBody Book bookDetails) {
        Book book = bookRepository.findById(isbn)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
        book.setTitle(bookDetails.getTitle());
        book.setPrice(bookDetails.getPrice());
        // Update other fields as per requirement [cite: 52]
        return ResponseEntity.ok(bookRepository.save(book));
    }

    @GetMapping("/search") 
    public List<Book> searchBooks(@RequestParam(required = false) String title, 
                                @RequestParam(required = false) String author) {
        if (title != null && author != null) return bookRepository.findByTitleAndAuthors_Name(title, author);
        if (title != null) return bookRepository.findByTitle(title);
        if (author != null) return bookRepository.findByAuthors_Name(author);
        return bookRepository.findAll();
    }

    @DeleteMapping("/{isbn}") 
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteBook(@PathVariable String isbn) {
        bookRepository.deleteById(isbn);
        return ResponseEntity.noContent().build();
    }
}

    

