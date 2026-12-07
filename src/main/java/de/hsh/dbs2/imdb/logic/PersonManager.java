package de.hsh.dbs2.imdb.logic;

import de.hsh.inform.dbs2.entities.Person;
import de.hsh.inform.dbs2.util.EMFSingleton;

import jakarta.persistence.EntityManager;

import java.util.ArrayList;
import java.util.List;

public class PersonManager {

	public List<String> getPersonList(String text) {

		try (EntityManager em = EMFSingleton
			.getEntityManagerFactory()
			.createEntityManager()) {

				List<Person> persons = em.createQuery(
					"SELECT p FROM Person p" +
					"WHERE LOCATE(LOWER(:text), LOWER(p.name)) > 0" +
					"ORDER BY p.name",
					Person.class)
					.setParameter("text", text)
					.getResultList();

				List<String> result = new ArrayList<>();

				for (Person person : persons) {
					result.add(person.getName());
				}

				return result;		
		}
	}

	public int getPerson(String name) {

		try (EntityManager em = EMFSingleton
			.getEntityManagerFactory()
			.createEntityManager()
		) {
			List<Person> persons = em.createQuery(
				"SELECT p FROM Person p WHERE p.name = :name",
				Person.class)
				.setParameter("name", name)
				.getResultList();

				if (persons.isEmpty()) {
					throw new IllegalArgumentException(
						"Person not found: " + name
					);
				}

				return Math.toIntExact(persons.get(0).getId());	
		}
	}
}