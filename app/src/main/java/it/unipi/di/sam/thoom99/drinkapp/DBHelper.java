package it.unipi.di.sam.thoom99.drinkapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import androidx.annotation.Nullable;

public class DBHelper extends SQLiteOpenHelper {
    public DBHelper(@Nullable Context context, @Nullable String name, @Nullable SQLiteDatabase.CursorFactory factory, int version) {
        super(context, name, factory, version);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS games (" +
                "id INTEGER PRIMARY KEY, " +
                "player1Name TEXT, " +
                "player2Name TEXT, " +
                "player1Points INTEGER, " +
                "player2Points INTEGER, " +
                "gamesPlayed INTEGER, " +
                "session INTEGER, " +  //bool: 0 se minigioco, 1 se sessione
                "finished INTEGER" +   //bool: 0 se in corso, 1 se finito
                ")");
    }

    public Cursor getAll() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query("games",new String[]{"id AS _id", "player1Name", "player2Name", "player1Points", "player2Points", "gamesPlayed", "session", "finished"}, null, null, null, null, null);
        //necessario id AS _id perche SimpleCursorAdapter richiede colonna chiamata _id anziche id
    }

    public long insertNewLine(String player1Name, String player2Name, int player1Score, int player2Score, int gamesPlayed, int session, int finished) {
        long result;
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("player1Name", player1Name);
        values.put("player2Name", player2Name);
        values.put("player1Points", player1Score);
        values.put("player2Points", player2Score);
        values.put("gamesPlayed", gamesPlayed);
        values.put("session", session); //1 per sessione e 0 per minigioco
        values.put("finished", finished); //1 per finito e 0 per in corso
        result = db.insert("games", null, values);
        db.close();
        return result;
    }

    public void clearTable() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM " + "games");
        db.close();
    }


    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

    }


}
