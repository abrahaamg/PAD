package es.ucm.fdi.pad.googlebooksclient;

import android.util.Log;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class BookInfo {
    private static final String TAG = "BookInfo";

    private String title;
    private String authors;
    private URL infoLink;

    // Constructor con String (más práctico)
    public BookInfo(String title, String authors, String infoLink) {
        this.title = title;
        this.authors = authors;
        try {
            this.infoLink = infoLink != null && !infoLink.isEmpty()
                    ? new URL(infoLink)
                    : null;
        } catch (MalformedURLException e) {
            Log.e(TAG, "URL inválida: " + infoLink);
            this.infoLink = null;
        }
    }
    public String getTitle() {
        return title;
    }
    public String getAuthors() {
        return authors;
    }
    public URL getInfoLink() {
        return infoLink;
    }
    public String getInfoLinkString() {
        return infoLink != null ? infoLink.toString() : "";
    }

    //parsea de JSON a Lista de BookInfo

    /*
    la estructura del JSON que devuelve la consulta API es:
  "kind": "books#volumes",
  "totalItems": 500,
  "items": [ <- esta clave es la que nos interesa
    {
      "id": "abc123",
      "volumeInfo": {
        "title": "El Hobbit",
        "authors": ["J.R.R. Tolkien", "x", "y", "z", etc],
        "infoLink": "https://..."
      }
    },
    {...}
  ]
}
    */
    public static List<BookInfo> fromJsonResponse(String jsonResponse) {
        List<BookInfo> bookList = new ArrayList<>();

        if (jsonResponse == null || jsonResponse.isEmpty()) {
            Log.e(TAG, "JSON vacío o nulo");
            return bookList;
        }

        try {
            JSONObject jsonObject = new JSONObject(jsonResponse);


            if (!jsonObject.has("items")) {
                Log.i(TAG, "No se encontraron resultados");
                return bookList;
            }

            //items es el array JSON que tienen la informacion que nos interesa sacar asi que lo recorremos
            //y creamos el objeto BookInfo
            JSONArray itemsArray = jsonObject.getJSONArray("items");

            for (int i = 0; i < itemsArray.length(); i++) {
                JSONObject item = itemsArray.getJSONObject(i);
                JSONObject volumeInfo = item.getJSONObject("volumeInfo");

                //descubri optString y en este caso es mejor que getString porque si no hay, pone el valor por defecto "Sin titulo"
                //ademas getString si no lo encuentra tira excepcion
                String title = volumeInfo.optString("title", "Sin título");

                String authors = "Sin autor";
                //si tiene autor recorremos el array de autores (puede tener 1, varios o ninguno)
                if (volumeInfo.has("authors")) {
                    JSONArray authorsArray = volumeInfo.getJSONArray("authors");
                    StringBuilder authorsBuilder = new StringBuilder();
                    for (int j = 0; j < authorsArray.length(); j++) {
                        if (j > 0) authorsBuilder.append(", ");
                        authorsBuilder.append(authorsArray.getString(j));
                    }
                    authors = authorsBuilder.toString();
                }

                String infoLink = volumeInfo.optString("infoLink", "");

                BookInfo book = new BookInfo(title, authors, infoLink);
                bookList.add(book);

                Log.d(TAG, "Libro procesado: " + title);
            }

        } catch (JSONException e) {
            Log.e(TAG, "Error parseando JSON: " + e.getMessage());
            e.printStackTrace();
        }

        return bookList;
    }
}