package io.github.kizerbo.autovenditapermutaapi.repository.adapter.db;

import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import io.github.kizerbo.autovenditapermutaapi.dto.StorageUploadResult;
import io.github.kizerbo.autovenditapermutaapi.repository.port.StoragePort;


// Questa classe è un adapter che implementa l'interfaccia StoragePort per interagire con Supabase Storage,

@Component
public class SuperbaseStorageAdapter implements StoragePort {
	
	
	private final String supabaseUrl;
	private final String servicekey;
	private final String bucketTradeIn;// nome del bucket privato su Supabase Storage dove vengono memorizzate le immagini di permuta.
	private final String CatalogBucket;// nome del bucket pubblico su Supabase Storage dove vengono memorizzate le immagini del catalogo auto e gli optional item.
	
	// RestTemplate è una classe di Spring che semplifica l'invio di richieste HTTP e la gestione delle risposte.
	private final RestTemplate rest;
	
	
	public SuperbaseStorageAdapter(
			
			// è l'indirizzo base del servizio Supabase, 
			//serve per costruire le URL per accedere alle risorse memorizzate.
			@Value("${supabase.url}")String supabaseUrl,
			
			// è la chiave segreta utilizzata per autenticare le richieste al servizio Supabase.
			@Value("${supabase.servicekey}")String servicekey, 
			
			// è il nome del bucket di archiviazione su Supabase dove vengono memorizzate le immagini di permuta.
			@Value("${supabase.bucket.tradein}")String tradeInBucket,
			
			// è il nome del bucket di archiviazione su Supabase dove vengono memorizzate le immagini del catalogo auto.
			@Value("${supabase.bucket.catalog}")String catalogBucket,
			
			RestTemplate rest

		){		
		
		this.supabaseUrl = supabaseUrl;
		this.servicekey = servicekey;
		this.bucketTradeIn = tradeInBucket;
		this.CatalogBucket = catalogBucket;
		this.rest = rest;
	}
	
									// -------------------------
								    // TRADE-IN (PRIVATE)
								    // -------------------------
	

	// Questo metodo implementa la logica per caricare un'immagine di permuta su Supabase Storage.
	
	@Override
	public StorageUploadResult uploadTradeInImage(Long quoteId, Long tradeInId, MultipartFile file) {
		
		String original = sanitize(file.getOriginalFilename());
		String ext = guessExt(original, file.getContentType());
		String storageKey = "quote/"+ quoteId + "/tradeIn/" + tradeInId + "/" + UUID.randomUUID() + ext;
	
		upload(bucketTradeIn, storageKey, file);
		
		return new StorageUploadResult(
				storageKey,
				original == null ? "unknown" : original,
				file.getContentType(),
				file.getSize()
		);
	}	
	
	
	
		

	@Override
	public String createSignedUrl(String storageKey, int expirationSeconds) {
		
		String endpoint = supabaseUrl + "/storage/v1/object/sign/" + bucketTradeIn + "/" + storageKey;
		
		HttpHeaders headers = baseAuthHeaders();
		
		//MediaType.APPLICATION_JSON è un tipo di contenuto che indica che il corpo della richiesta è in formato JSON.
		headers.setContentType(MediaType.APPLICATION_JSON);
		
		//expiresIn riconosciuto da Supabase come parametro per specificare la durata dell'URL firmato in secondi.
		Map<String, Object> body = Map.of("expiresIn", expirationSeconds);
		
		// Qui inviamo la richiesta POST a Supabase per generare l'URL firmato. La risposta 
		// conterrà l'URL firmato se la richiesta è andata a buon fine.
		// Map.class indica che ci aspettiamo una risposta in formato JSON che verrà convertita in una mappa Java (Map<String, Object>).
		ResponseEntity<Map> response =  rest.exchange(endpoint, HttpMethod.POST, new HttpEntity<>(body, headers), Map.class);
		
		if( !response.getStatusCode().is2xxSuccessful()) {
			throw new RuntimeException("Failed to create signed URL: " + response.getStatusCode() + " - " + response.getBody());
		}
		
		Object signed = response.getBody().get("signedURL");
		
		// Supabase potrebbe restituire la chiave della signed URL con nomi diversi
		// ("signedURL" oppure "signedUrl") a seconda della versione/API.
		// Prima proviamo con "signedURL", se è null tentiamo con "signedUrl".
		// Se entrambe sono assenti, consideriamo la risposta non valida e lanciamo eccezione.
		
		if(signed == null) signed = response.getBody().get("signedUrl");
		if(signed == null) throw new RuntimeException("Signed URL not found in response: " + response.getBody());
			
		String signedPath = signed.toString();
		
		if (signedPath.startsWith("http")) {
		    return signedPath;
		}

		// se Supabase ritorna "/object/..." allora aggiungi "/storage/v1"
		if (signedPath.startsWith("/object/")) {
		    return supabaseUrl + "/storage/v1" + signedPath;
		}

		// se ritorna già "/storage/v1/..." allora va bene così
		return supabaseUrl + signedPath;
	
	}
	
									
									    // -------------------------
									    // CATALOGO (PUBLIC)
										// -------------------------
	
	// Questo metodo implementa la logica per caricare un'immagine del catalogo su Supabase Storage.
	@Override
	public StorageUploadResult uploadCatalogImage(String folder, Long entityId, MultipartFile file) {
		
		String original = sanitize(file.getOriginalFilename());
        String ext = guessExt(original, file.getContentType());
        
        // folder: "cars" oppure "optionals"
        String storageKey = folder + "/" + entityId + "/" + UUID.randomUUID() + ext;
        
        upload(CatalogBucket, storageKey, file);
        
        return new StorageUploadResult(
                storageKey,
                original == null ? "unknown" : original,
                file.getContentType(),
                file.getSize()
        );
	}

	@Override
	public String publicUrl(String storageKey) {
		// URL pubblico standard Supabase
        return supabaseUrl + "/storage/v1/object/public/" + CatalogBucket + "/" + storageKey;
	}
	
		
										// -------------------------
									    // HELPERS
									    // -------------------------
		
	
	// Questo metodo cerca di indovinare l'estensione del file in base al nome originale 
	// e al tipo di contenuto.
	private String guessExt(String original, String contentType) {
		
		if(original != null && original.contains(".")) return original.substring(original.lastIndexOf("."));
		if("image/png".equals(contentType)) return ".png";
		if("image/jpeg".equals(contentType)) return ".jpg";
		if("image.webp".equals(contentType)) return ".webp";
		return "";
	}


	// Questo metodo prende una stringa (in questo caso, il nome originale del file)
	// e sostituisce eventuali caratteri di barra ("/" o "\\") con un underscore ("_").
	
	private String sanitize(String name) {
		if(name == null) return null;
		return name.replace("\\", "_").replace("/", "_");	
	}
	
	// Questo metodo crea un oggetto HttpHeaders con le intestazioni di autenticazione necessarie per le richieste a Supabase.
	
	private HttpHeaders baseAuthHeaders() {
		HttpHeaders headers = new HttpHeaders();
		
		// Supabase richiede che le richieste di upload siano autenticate utilizzando un token Bearer
		// Authorization: Bearer {servicekey}
		headers.set("Authorization",  "Bearer " + servicekey);
		
		// identificazione progetto Supabase, che può essere necessaria per alcune operazioni,
		//anche se in genere è sufficiente il token Bearer.
		headers.set("apikey", servicekey);
		
		return headers;
	}

	
	// Questo metodo implementa la logica per caricare un file su Supabase Storage.
	// Prende il nome del bucket, la chiave di archiviazione e il file da caricare.
	
	private void upload(String bucket,String storageKey, MultipartFile file) {
		
		//supabase richiede una chiamata HTTP POST per caricare un file, quindi qui dovremmo 
		//implementare la logica per inviare il file a Supabase utilizzando l'endpoint di upload.
		// L'endpoint per caricare un file su Supabase Storage è generalmente del tipo:
		// {supabaseUrl}/storage/v1/object/{bucket}/{storageKey}
		
		String endpoint = supabaseUrl + "/storage/v1/object/" + bucket + "/" + storageKey;
			
		HttpHeaders headers = baseAuthHeaders();
		
		// Supabase supporta un'intestazione "x-upsert" che, se impostata su "true",
		// consente di sovrascrivere un file esistente con lo stesso nome.
		headers.set("x-upsert", "true");
		
		if(file.getContentType() != null) {
			
			// MediaType.parseMediaType(file.getContentType()) è un metodo che converte una stringa
			// di tipo MIME (come "image/png") in un oggetto MediaType che Spring può utilizzare per
			//impostare correttamente l'intestazione Content-Type della richiesta HTTP.
			
			headers.setContentType(MediaType.parseMediaType(file.getContentType()));
		}
		
		byte[] bytes;
		try { bytes = file.getBytes(); }
		catch(Exception e) {throw new RuntimeException("Failed to read file bytes", e);};
		
		/* Qui inviamo la richiesta POST a Supabase per caricare il file. La risposta conterrà informazioni
		
		Sttruttura generale della chiamata con RestTemplate:
		
		ResponseEntity<T> response =
	    restTemplate.exchange(
	            URL,
	            HttpMethod,       -> tipo di richiesta HTTP (es. HttpMethod.POST, HttpMethod.GET, ecc.)
	            HttpEntity<BODY>, -> qui mettiamo i dati da inviare (in questo caso, i byte del file e le intestazioni)
	            ResponseType.class -> tipo di dato che ci aspettiamo in risposta (es. String.class, MyResponse.class, ecc.)
	        );
	        
	        ResponseEntity<T> Contiene 3 cose principali: Status Code,Headers,Body(in questo caso vuoto o con info sull'upload)	
	
	    */
		
		ResponseEntity<String> response =  rest.exchange(endpoint, HttpMethod.POST, new HttpEntity<>(bytes, headers), String.class);
		if(!response.getStatusCode().is2xxSuccessful()) {
			throw new RuntimeException("Failed to upload file to Supabase: " + response.getStatusCode() + " - " + response.getBody());
		}
		
	}
	
	
	
}	
