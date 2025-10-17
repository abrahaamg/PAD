package es.ucm.fdi.pad.googlebooksclient;

import android.content.Context;
import android.util.Log;
import androidx.loader.content.AsyncTaskLoader;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;


public class BookLoader extends AsyncTaskLoader<List<BookInfo>> {
    private static final String TAG = "BookLoader"; //para logs (lo pongo solo aqui pero en las demas clases tambien aparece)
    private static final String API_KEY = BuildConfig.GOOGLE_BOOKS_API_KEY;
    private static final String BASE_URL = "https://www.googleapis.com/books/v1/volumes";

    private String queryString; //que buscar (va en la url)
    private String printType; //libro, revista o ambos

    public BookLoader(Context context, String queryString, String printType) {
        super(context);
        this.queryString = queryString;
        this.printType = printType;
    }

    @Override
    protected void onStartLoading() {
        Log.d(TAG, "onStartLoading llamado");
        forceLoad(); // forzar carga siempre para eliminar lo antiguo
    }

    @Override
    public List<BookInfo> loadInBackground() {
        Log.d(TAG, "loadInBackground iniciado");

        // esto realiza la petición HTTP y obtiene el JSON
        String jsonResponse = getBookInfoJson(queryString, printType);

        if (jsonResponse == null || jsonResponse.isEmpty()) {
            Log.e(TAG, "Respuesta JSON vacía");
            return null;
        }

        // convertir JSON a lista de BookInfo
        List<BookInfo> books = BookInfo.fromJsonResponse(jsonResponse);
        Log.d(TAG, "Total de libros obtenidos: " + (books != null ? books.size() : 0));

        return books;
    }
    private String getBookInfoJson(String queryString, String printType) {
        HttpURLConnection urlConnection = null;
        BufferedReader reader = null;
        String bookJSONString = null;

        try {
            // construimos la URL para conectarnos a la API
            String urlString = BASE_URL + "?q=" + queryString + //despues de "q" va lo que queremos buscar
                    "&maxResults=20" + //se sobreentiende
                    "&key=" + API_KEY; //la Clave API para conectarnos

            // si no estas buscando por "todos" se le añade el filtro del tipo de publicación a la url (libro o revista)
            if (!printType.equals("all")) {
                urlString += "&printType=" + printType;
            }

            Log.d(TAG, "URL de petición: " + urlString);

            URL url = new URL(urlString);

            // abrimos conexion
            urlConnection = (HttpURLConnection) url.openConnection(); //casteamos a HTTP
            urlConnection.setRequestMethod("GET");
            urlConnection.connect();

            // verificar codigo de respuesta (200, 404 o 500)
            int responseCode = urlConnection.getResponseCode();
            Log.d(TAG, "Código de respuesta: " + responseCode);

            if (responseCode != 200) {
                Log.e(TAG, "Error en la petición: " + responseCode);
                return null;
            }

            // leemos la respuesta
            InputStream inputStream = urlConnection.getInputStream();
            //usamos buffer para leer linea por linea mas eficientemente
            reader = new BufferedReader(new InputStreamReader(inputStream));
            StringBuilder buffer = new StringBuilder();
            String line;

            //lee lina a linea y si no ha acabado se lo añade al bufer
            while ((line = reader.readLine()) != null) {
                buffer.append(line);
                buffer.append("\n");
            }

            if (buffer.length() == 0) {
                Log.e(TAG, "Stream vacío");
                return null;
            }

            //cojo los primeros 200 caracteres para no saturar el log
            bookJSONString = buffer.toString();
            Log.d(TAG, "JSON recibido (primeros 200 caracteres): " +
                    bookJSONString.substring(0, Math.min(200, bookJSONString.length())));

        } catch (IOException e) {
            Log.e(TAG, "Error de red: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // cerramos conexion
            if (urlConnection != null) {
                urlConnection.disconnect();
            }
            // cerramos reader
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                    Log.e(TAG, "Error cerrando reader: " + e.getMessage());
                }
            }
        }

        return bookJSONString;
    }
}