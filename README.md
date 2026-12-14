# HW2 - Obstacle Race 🏎️

An Android obstacle race game written in Kotlin - the continuation of HW1.
Drive on a five-lane road, avoid the rocks, collect coins, and get into the top 10.

## Screens
1. **Menu** - choose how to drive:
   - Buttons - Slow
   - Buttons - Fast
   - Sensor - tilt the phone
   - High Scores
2. **Game** - the road, the car, lives, odometer and coins.
3. **High Scores** - two fragments:
   - **Top 10 table** - the 10 highest scores since the app was installed.
   - **Map** - where each high score was set. Tapping a row in the table moves the map to that location.

## Features
- App icon
- Tilt right to move right, tilt left to move left (accelerometer)
- A wider five-lane road
- A longer road (10 rows)
- Crash sound (plus Toast and vibration)
- Coins on the road - each coin is worth 10 points
- Odometer - distance counter
- Menu with three options: 2 button modes (slow / fast) and 1 sensor mode
- **Bonus:** in sensor mode, tilt the phone forward to drive faster and back to drive slower
- 3 lives - when they run out, the score is saved and the high scores screen opens

**Score** = distance + 10 × coins

## Implementation
- **No Canvas** - the road is a grid of `AppCompatImageView`s (10 rows × 5 lanes + car row). Movement is shown only by changing images and visibility.
- `logic/GameManager` - game logic only: the road matrix (empty / rock / coin), car lane, lives, distance, coins and score.
- `utilities/TiltDetector` + `interfaces/TiltCallback` - accelerometer: X axis to move, Y / Z axes for speed.
- `utilities/SignalManager` - Toast, vibration and sounds (singleton).
- `utilities/SharedPreferencesManager` + `utilities/ScoreManager` - the top 10 scores saved as JSON with Gson.
- `utilities/LocationHelper` - the location saved with each score (runtime permission, asked in the menu).
- `ui/HighScoreFragment` (RecyclerView) and `ui/MapFragment` (OpenStreetMap - osmdroid) talk through `interfaces/Callback_HighScoreClicked`.
- A `Handler` + `Runnable` game loop starts in `onStart` and stops in `onStop`. The game state is kept with `onSaveInstanceState`.

## Demo video
The demo video is attached to the submission.
