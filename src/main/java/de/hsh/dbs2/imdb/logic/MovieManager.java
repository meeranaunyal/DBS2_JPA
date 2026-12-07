package de.hsh.dbs2.imdb.logic;


import de.hsh.dbs2.imdb.logic.dto.CharacterDTO;
import de.hsh.dbs2.imdb.logic.dto.MovieDTO;
import de.hsh.dbs2.imdb.persistence.MovieGenre;
import de.hsh.dbs2.imdb.util.DBConnection;
import de.hsh.inform.dbs2.entities.Genre;
import de.hsh.inform.dbs2.entities.Movie;
import de.hsh.inform.dbs2.entities.MovieCharacter;
import de.hsh.inform.dbs2.entities.Person;
import de.hsh.inform.dbs2.util.EMFSingleton;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.audit.EntityTrackingChangesetListener;


public class MovieManager {

	/**
	 * Ermittelt alle Filme, deren Filmtitel den Suchstring enthaelt.
	 * Wenn der String leer ist, sollen alle Filme zurueckgegeben werden.
	 * Der Suchstring soll ohne Ruecksicht auf Gross-/Kleinschreibung verarbeitet werden.
	 * @param search Suchstring.
	 * @return Liste aller passenden Filme als MovieDTO
	 * @throws Exception Beschreibt evtl. aufgetretenen Fehler
	 */
	public MovieDTO getMovie(long movieId){
		
		try(EntityManager em = EMFSingleton.getEntityManagerFactory()
				.createEntityManager()){
			
			Movie movie = em.find(Movie.class, movieId);
					
			if(movie == null){
				throw new IllegalArgumentException("Movie not found: "+ movieId);
			}

		return toDTO(movie);
		}
	}

	/**
	 * Speichert die uebergebene Version des Films neu in der Datenbank oder aktualisiert den
	 * existierenden Film.
	 * Dazu werden die Daten des Films selbst (Titel, Jahr, Typ) beruecksichtigt,
	 * aber auch alle Genres, die dem Film zugeordnet sind und die Liste der Charaktere
	 * auf den neuen Stand gebracht.
	 * @param movieDTO Film-Objekt mit Genres und Charakteren.
	 * @throws Exception Beschreibt evtl. aufgetretenen Fehler
	 */
	public List<MovieDTO> getMovieList(String search){
		
		try(EntityManager em = EMFSingleton.getEntityManagerFactory()
			.createEntityManager()){

			List<Movie> movies = em.createQuery(
				"SELECT m FROM MOVIE m" + 
				"WHERE LOCATE(LOWER(:search), LOWER(m.title)) > 0" +
				"ORDER BY m.title",
				Movie.class
			).setParameter("search", search).getResultList();

			List<MovieDTO> result = new ArrayList<>();

			for(Movie movie : movies){
				result.add(toDTO(movies));
			}

			return result;
			
		}
	}

	/**
	 * Loescht einen Film aus der Datenbank. Es werden auch alle abhaengigen Objekte geloescht,
	 * d.h. alle Charaktere und alle Genre-Zuordnungen.
	 * @param movieId id des zu löschenden Films
	 * @throws Exception Beschreibt evtl. aufgetretenen Fehler
	 */
	public MovieDTO toDTO(Movie movie) {
		
		MovieDTO dto = new MovieDTO();

		dto.setId(movie.getId());
		dto.setTitle(movie.getTitle());
		dto.setYear(movie.getYear());
		dto.setType(movie.getType());

		for(Genre genre : movie.getGenres()){
			dto.getGenres().add(genre.getGenre());
		}

		for(MovieCharacter character : movie.getCharacters()){
			CharacterDTO characterDTO = new CharacterDTO();

			characterDTO.setCharacter(character.getCharacter());
			characterDTO.setAlias(character.getAlias());
			characterDTO.setPerson(character.getPerson().getName());

			dto.getCharacters().add(characterDTO);
		}

		return dto;
	}

	/**
	 * Ermittelt alle Daten zu einem Movie (d.h. auch Genres und Charaktere) und
	 * trägt diese Daten in einem MovieDTO-Objekt ein.
	 * @param movieId ID des Films der eingelesen wird.
	 * @return MovieDTO-Objekt mit allen Informationen zu dem Film
	 * @throws Exception Z.B. bei Datenbank-Fehlern oder falls der Movie nicht existiert.
	 */
	public void insertUpdateMovie(MovieDTO dto) {
		
		try(EntityManager em = EMFSingleton.getEntityManagerFactory()
				.createEntityManager()) {
			
			EntityTransaction trx = em.getTransaction();

			try{
				trx.begin();

				Movie movie;

				boolean isNew = dto.getId() == null;

				if(isNew) {
					movie = new Movie();
				} else {
					movie = em.find(Movie.class, dto.getId());

					if(movie == null){
						throw new IllegalArgumentException("Movie not found");
					}
				}

				movie.setTitle(dto.getTitle());
				movie.setYear(dto.getYear());
				movie.setType(dto.getType());


				movie.getGenres().clear();

				for(String genrename : dto.getGenres()){

					List<Genre> genres = em.createQuery(
						"SELECT g FROM Genre g " +
						"WHERE g.genre = :name ORDER BY g.id",
						Genre.class
					)
					.setParameter("name", genrename)
					.getResultList();

					if(genres.isEmpty()){
						throw new IllegalArgumentException("Genre not found: " + genreName);
					}

					movie.getGenres().add(genres.get(0));
				}

				movie.getCharacters().clear();

				int position = 1;

				for(CharacterDTO characterDTO : dto.getCharacters()) {
					Person person = em.createQuery(
						"SELECT p FROM Person p " +
						"WHERE p.name = :name",
						Person.class
					)
					.setParameter("name", characterDTO.getPerson())
					.getSingleResult();

					MovieCharacter character = new MovieCharacter();

					character.setCharacter(characterDTO.getCharacter());
					character.setAlias(characterDTO.getAlias());
					character.setPerson(person);
					character.setPosition(position++);

					movie.addCharacter(character);
				}

				if(isNew) {
					em.persist(movie);
				}

				trx.commit();

				dto.setId(movie.getId());
			} catch (Exception ex) {
				if(trx.isActive()){
					trx.rollback();
				}
				throw ex;
			}

		}
	}

	public void deleteMovie(long movieId){

		try (EntityManager em = EMFSingleton
				.getEntityManagerFactory()
				.createEntityManager()
			){
			EntityTransaction trx = em.getTransaction();

			try{
				trx.begin();

				Movie movie = em.find(Movie.class, movieId);

				if(movie == null){
					throw new IllegalArgumentException(
					"Movie not found: "+ movieId);	
				}

				em.remove(movie);
				trx.commit();
			} catch (Exception e) {
				if(trx.isActive()){
					trx.rollback();
				}	
				throw e;
			}
		}
	}
		
}
