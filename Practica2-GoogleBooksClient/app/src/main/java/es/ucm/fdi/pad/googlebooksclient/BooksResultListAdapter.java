package es.ucm.fdi.pad.googlebooksclient;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class BooksResultListAdapter extends RecyclerView.Adapter<BooksResultListAdapter.ViewHolder> {

    //esta clase basicamente coge la informacion de los libros(List<BookInfo) y la convierte en vistas en el RecyclerView
    private ArrayList<BookInfo> mBooksData;
    private Context mContext;

    public BooksResultListAdapter(Context context) {
        this.mContext = context;
        this.mBooksData = new ArrayList<>();
    }

    public void setBooksData(List<BookInfo> data) {
        this.mBooksData.clear();
        if (data != null) {
            this.mBooksData.addAll(data);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // convierte XML (book_item.xml) en algo que se pueda ver en la pantalla (ViewHolder)
        View view = LayoutInflater.from(mContext)
                .inflate(R.layout.book_item, parent, false);
        return new ViewHolder(view); //el ViewHolder es la tarjeta con los huecos de la informacion pero SIN INFORMACION
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        // obtener el libro de la posicion actual
        BookInfo currentBook = mBooksData.get(position);

        holder.titleTextView.setText(currentBook.getTitle());
        holder.authorsTextView.setText(currentBook.getAuthors());
        holder.urlTextView.setText(currentBook.getInfoLinkString());

        // configular el click la URL en el navegador
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String url = currentBook.getInfoLinkString();
                if (url != null && !url.isEmpty()) {
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    mContext.startActivity(browserIntent); //abrir la URL en el navegador
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return mBooksData.size();
    }
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView titleTextView;
        TextView authorsTextView;
        TextView urlTextView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            // Obtener referencias a las vistas
            titleTextView = itemView.findViewById(R.id.textViewTitle);
            authorsTextView = itemView.findViewById(R.id.textViewAuthors);
            urlTextView = itemView.findViewById(R.id.textViewUrl);
        }
    }
}