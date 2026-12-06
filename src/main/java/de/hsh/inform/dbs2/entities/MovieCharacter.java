package de.hsh.inform.dbs2.entities;
import jakarta.persistence.*;


@Entity 
@Table(name = "UE08_MOVIECHARACTER")


public class MovieCharacter {

	@Id 
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	private Long id;

	@Column(name = "character_name", nullable = false)
	private String character;

	private String alias;

	private Integer position;
	@ManyToOne(optional = false)
	@JoinColumn(name = "movieid", nullable = false)
	private Movie movie;

	@ManyToOne(optional = false)
	@JoinColumn(name = "personid", nullable = false)
	private Person person;

	public MovieCharacter() {

	}

	public Long getId() {
		return id;
	}

	public String getCharacter() {
		return character;
	}

	public void setCharacter(String character) {
		this.character = character;
	}

	public String getAlias() {
		return alias;
	}

	public void setAlias(String alias) {
		this.alias = alias;
	}

	public Integer getPosition() {
		return position;
	}

	public void setPosition(Integer position) {
		this.position = position;
	}
	
	public Movie getMovie() {
		return movie;
	}

	public void setMovie(Movie movie) {
		this.movie = movie;
	}

	public Person getPerson() {
		return person;
	}

	public void setPerson(Person person) {
		this.person = person;
	}
	
}
