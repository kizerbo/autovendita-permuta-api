package io.github.kizerbo.autovenditapermutaapi.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.github.kizerbo.autovenditapermutaapi.importer.CsvToDbImporter;

@Configuration
public class CsvToDbImportConfig {
	
	/*
	 *  CommandLineRunner è una interfaccia funzionale con un solo metodo run che accetta un array di stringhe:
	 * CommandLineRunner serve a dire a Spring Boot: “Esegui QUESTO codice automaticamente subito dopo l’avvio dell’app”
	 * perche solo @Configuration non basta a far eseguire il codice all'avvio,@Configuration dice solo che questa classe contiene
	 * dei bean da gestire per l'iniezione delle dipendenze.e @bean dice a Spring di creare e gestire un'istanza di quella classe 
	 * come bean senza dire quando eseguirla e senza eseguire nessun codice dentro(nel nostro caso importIfEnabled).
	 * quindi per eseguire del codice all'avvio serve CommandLineRunner.
	 * 
	 * e args sono gli argomenti della riga di comando passati all'applicazione all'avvio.se vuoto,nessun argomento è stato passato.
	 * equindi in questo caso non li usiamo.
	 */
	
	@Bean
	CommandLineRunner runImporter(CsvToDbImporter importer) {
		return args -> importer.importIfEnabled();
	}
	
}





/*
 

	public interface CommandLineRunner {
    	void run(String... args);
	}
 * 
 * 
 * 
 * equivalente a scrivere cosi:
 * 
 *
 *  CommandLineRunner runImporter(CsvToDbImporter importer) {
 
	 	return new CommandLineRunner() {
	    	@Override
	    	public void run(String... args) {
	        	importer.importIfEnabled();
	        	}
		};
	}
		
}*/
