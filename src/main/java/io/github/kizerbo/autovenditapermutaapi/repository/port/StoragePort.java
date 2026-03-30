package io.github.kizerbo.autovenditapermutaapi.repository.port;

import org.springframework.web.multipart.MultipartFile;

import io.github.kizerbo.autovenditapermutaapi.dto.StorageUploadResult;

public interface StoragePort {
	
	// serve per caricare un'immagine di permuta associata a una quotazione e a un'auto da permutare.
	// Restituisce un oggetto StorageUploadResult che contiene informazioni sull'immagine caricata,
	// come la chiave di archiviazione, il nome originale del file, il tipo di contenuto e la
	// dimensione del file.
	
	StorageUploadResult uploadTradeInImage(Long quoteId, Long tradeInId, MultipartFile file);
	
	
	// Questo metodo serve per generare un URL firmato che consente l'accesso temporaneo 
	// a un'immagine di permuta archiviata nel nostro caso su supabase storage. Prende in input
	// la chiave di archiviazione dell'immagine e il numero di secondi per cui l'URL sarà valido.
	
	String createSignedUrl(String storageKey, int expirationSeconds);           
	
	// Questo metodo serve per caricare un'immagine del catalogo associata a optional/car.
	StorageUploadResult uploadCatalogImage(String folder, Long string, MultipartFile file);
	
	// Questo metodo serve per generare un URL pubblico per un'immagine del catalogo,
	// che può essere utilizzato per visualizzare l'immagine direttamente nel frontend.
	String publicUrl(String storageKey);

}
