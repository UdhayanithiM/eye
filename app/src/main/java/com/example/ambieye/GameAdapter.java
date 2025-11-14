package com.example.ambieye;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class GameAdapter extends RecyclerView.Adapter<GameAdapter.GameViewHolder> {

    private List<Game> gameList;
    private Context context;

    public GameAdapter(Context context, List<Game> gameList) {
        this.context = context;
        this.gameList = gameList;
    }

    @NonNull
    @Override
    public GameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_game, parent, false);
        return new GameViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GameViewHolder holder, int position) {
        // Get the game data
        Game game = gameList.get(position);

        holder.gameTitle.setText(game.title);
        holder.gameDescription.setText(game.description);

        holder.playBtn.setOnClickListener(v -> {

            // --- THIS IS THE FIX ---
            // 1. Create an Intent to start GameIntroActivity, NOT the game.
            Intent intent = new Intent(context, GameIntroActivity.class);

            // 2. Pass ALL the game data to the Intro activity.
            intent.putExtra("GAME_TITLE", game.title);
            intent.putExtra("GAME_DESC", game.description);
            intent.putExtra("GAME_TYPE", game.type);

            // 3. Pass the game's class name as a String, which GameIntroActivity expects.
            intent.putExtra("GAME_ACTIVITY", game.activityClass.getName());

            // 4. Add the missing static info (you can make this dynamic later)
            intent.putExtra("GAME_POINTS", "100 Points");
            intent.putExtra("GAME_TIME", "10 Mins");

            // 5. Start the GameIntroActivity
            context.startActivity(intent);
            // --- END OF FIX ---
        });
    }

    @Override
    public int getItemCount() {
        return gameList.size();
    }

    static class GameViewHolder extends RecyclerView.ViewHolder {
        TextView gameTitle, gameDescription;
        Button playBtn;

        public GameViewHolder(@NonNull View itemView) {
            super(itemView);
            gameTitle = itemView.findViewById(R.id.gameTitle);
            gameDescription = itemView.findViewById(R.id.gameDescription);
            playBtn = itemView.findViewById(R.id.playBtn);
        }
    }
}