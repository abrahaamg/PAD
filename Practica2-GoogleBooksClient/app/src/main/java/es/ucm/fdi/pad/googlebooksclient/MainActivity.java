package es.ucm.fdi.pad.googlebooksclient;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.loader.app.LoaderManager;
import androidx.loader.content.Loader;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    private static final int BOOK_LOADER_ID = 1;

    // vistas
    private EditText editTextTitle;
    private EditText editTextAuthor;
    private RadioGroup radioGroupType;
    private TextView textViewStatus;
    private RecyclerView recyclerViewResults;

    private BooksResultListAdapter booksAdapter;

    // callbacks del Loader
    private BookLoaderCallbacks bookLoaderCallbacks;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); //buscar en activity_main.xml

        Log.d(TAG, "onCreate llamado");

        // iniciar vistas
        editTextTitle = findViewById(R.id.editTextTitle);
        editTextAuthor = findViewById(R.id.editTextAuthor);
        radioGroupType = findViewById(R.id.radioGroupType);
        textViewStatus = findViewById(R.id.textViewStatus);
        recyclerViewResults = findViewById(R.id.recyclerViewResults);

        // configurar el RecyclerView
        recyclerViewResults.setLayoutManager(new LinearLayoutManager(this)); //vertical
        booksAdapter = new BooksResultListAdapter(this);
        recyclerViewResults.setAdapter(booksAdapter);

        bookLoaderCallbacks = new BookLoaderCallbacks();

        // inicializar el loader si ya existe uno
        LoaderManager loaderManager = LoaderManager.getInstance(this);
        if (loaderManager.getLoader(BOOK_LOADER_ID) != null) { //por si rotas la pantalla o algo asi no crear otro porque ese Loader sigue vivo
            loaderManager.initLoader(BOOK_LOADER_ID, null, bookLoaderCallbacks);
        }
    }

    //conectado con android:onClick="searchBooks" en el xml
    public void searchBooks(View view) {
        Log.d(TAG, "searchBooks llamado");

        String title = editTextTitle.getText().toString().trim();
        String author = editTextAuthor.getText().toString().trim();

        StringBuilder queryBuilder = new StringBuilder();

        // determinar  tipo de busqueda
        int selectedRadioId = radioGroupType.getCheckedRadioButtonId();
        String printType = "all";
        boolean isMagazine = false;

        if (selectedRadioId == R.id.radioBooks) {
            printType = "books";
        } else if (selectedRadioId == R.id.radioMagazines) {
            printType = "magazines";
            isMagazine = true;
        }

        // construir la consulta segun el tipo

        // revistas -> solo titulo NO AUTOR
        if (isMagazine) {
            if (title.isEmpty()) {
                textViewStatus.setText("Por favor, introduce un título");
                return;
            }
            queryBuilder.append(title);
        } else {
            // libros y búsqueda general
            if (title.isEmpty() && author.isEmpty()) {
                textViewStatus.setText("Por favor, introduce título y/o autor");
                return;
            }

            if (!author.isEmpty()) {
                queryBuilder.append("inauthor:").append(author);
            }

            if (!title.isEmpty()) {
                if (queryBuilder.length() > 0) {
                    queryBuilder.append("+");
                }
                queryBuilder.append("intitle:").append(title);
            }
        }

        String queryString = queryBuilder.toString();
        //quedaria algo como inauthor:Tolkien+intitle:El Hobbit
        //y la url seria https://www.googleapis.com/books/v1/volumes?q=inauthor:Tolkien+intitle:El Hobbit&maxResults=20&key=...
        Log.d(TAG, "Query: " + queryString + ", PrintType: " + printType);

        // mostrar texto de cargando
        textViewStatus.setText("Cargando...");

        // preparando bundle con los parámetros de búsqueda (un bundle es como un map)
        Bundle queryBundle = new Bundle();
        queryBundle.putString(BookLoaderCallbacks.EXTRA_QUERY, queryString);
        queryBundle.putString(BookLoaderCallbacks.EXTRA_PRINT_TYPE, printType);

        LoaderManager.getInstance(this).restartLoader(BOOK_LOADER_ID, queryBundle, bookLoaderCallbacks);
    }

    public void updateBooksResultList(List<BookInfo> books) {
        Log.d(TAG, "updateBooksResultList llamado con " + (books != null ? books.size() : 0) + " libros");

        if (books != null && !books.isEmpty()) {
            textViewStatus.setText("Resultados");
            booksAdapter.setBooksData(books);
            booksAdapter.notifyDataSetChanged();
        } else {
            textViewStatus.setText("No se han encontrado resultados");
            booksAdapter.setBooksData(null);
            booksAdapter.notifyDataSetChanged();
        }
    }

    public class BookLoaderCallbacks implements LoaderManager.LoaderCallbacks<List<BookInfo>> {
        public static final String EXTRA_QUERY = "query";
        public static final String EXTRA_PRINT_TYPE = "printType";

        @NonNull
        @Override
        public Loader<List<BookInfo>> onCreateLoader(int id, @Nullable Bundle args) {
            Log.d(TAG, "onCreateLoader llamado");

            String queryString = "";
            String printType = "all";

            if (args != null) {
                queryString = args.getString(EXTRA_QUERY, "");
                printType = args.getString(EXTRA_PRINT_TYPE, "all");
            }

            Log.d(TAG, "Creando loader con query: " + queryString + ", printType: " + printType);

            return new BookLoader(MainActivity.this, queryString, printType);
        }

        @Override
        public void onLoadFinished(@NonNull Loader<List<BookInfo>> loader, List<BookInfo> data) {
            Log.d(TAG, "onLoadFinished llamado");
            updateBooksResultList(data);
        }

        @Override
        public void onLoaderReset(@NonNull Loader<List<BookInfo>> loader) {
            Log.d(TAG, "onLoaderReset llamado");
            updateBooksResultList(null);
        }
    }
}