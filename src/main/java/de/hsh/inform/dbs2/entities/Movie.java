package de.hsh.inform.dbs2.entities;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

@Entity()
@Table(name = "UE08_MOVIE")
public class Movie {

    @Id @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    private String title;

    private String type;

    private int year;

    @ManyToMany 
    @JoinTable(
        name = "UE08_MOVIE_GENRE",
        joinColumns = @JoinColumn(name ="movieid"),
        inverseJoinColumns = @JoinColumn(name = "genreid")
    )
    private Set<Genre> genres = new HashSet<>();

    @OneToMany(
        mappedBy = "movie",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    @OrderBy("position ASC")
    private List<MovieCharacter> characters =new ArrayList<>();

    public Movie(String title, String type, int year) {
        this.title = title;
        this.type = type;
        this.year = year;
    }

    public Movie() {

    }

    public String getTitle() {
        return title;
    }

    public Long getId() {
        return id;
    }

    public String getType(){
        return type;
    }

    public void setTitle(String title){
        this.title = title;
    }

    public void setType(String type){
        this.type = type;
    }
  
    public int getYear(){
        return year;
    }

    public void setYear(int year){
        this.year = year;
    }

    public Set<Genre> getGenres(){
        return genres;
    }

    public List<MovieCharacter> getCharacters(){
        return characters;
    }

    public void addCharacter(MovieCharacter character) {
        characters.add(character);
        character.setMovie(this);
    }

    public void removeCharacter(MovieCharacter character){
        characters.remove(character);
        character.setMovie(null);
    }
}
