package de.hsh.inform.dbs2.entities;

import jakarta.persistence.*;

@Entity
@Table(name ="UE08_GENRE")
public class Genre {
    

    @Id 
    @GeneratedValue (strategy = GenerationType.SEQUENCE)
    private long id;

    @Column(nullable = false)
    private String genre;

    public Genre(){
    }

    public Genre(String genre){
        this.genre =genre;  
    }

    public long getId(){
        return id;
    }

    public String getGenre(){
        return genre;
    }

    public void setGenre(String genre){
        this.genre = genre;
    }
}
