# A/B testing

Experiments run with **Firebase A/B Testing on Remote Config**. The app side is ready but holds no experiment
yet: `Experiments.all` is empty, so nothing changes for anyone until you add one. Start only once there is enough
traffic for a result (a few thousand weekly users per variant as a rough guide).

## Adding an experiment

1. Define it in `app/src/main/java/com/moneytrack/experiments/domain/Experiments.kt`:

   ```kotlin
   val HomeTips = Experiment(key = "home_tips", variants = listOf("control", "tips"))
   val all: List<Experiment> = listOf(HomeTips)
   ```

   The first variant is the control: everyone gets it offline, on first launch, outside the test, and when
   Remote Config holds a value the app doesn't know.
2. Branch where the UI differs: inject `ExperimentAssignments` (Hilt singleton) into the ViewModel and call
   `variant(Experiments.HomeTips)` when the screen shows. That call logs `experiment_exposure` once per launch and
   sets the `exp_home_tips` user property, so read it there and not at app start.
3. Ship the release with both variants built in.

## Running it in Firebase

1. Firebase console > **A/B Testing** > **Create experiment** > **Remote Config**.
2. Target the MoneyTrack Android app (`io.github.shyakdas.moneytrack`).
3. Variants: set the parameter (`home_tips`) to each value from the code (`control`, `tips`).
4. Goal: pick the metric that decides it, for example `expense_saved` or retention. Add `experiment_exposure` as
   an activation event if you want only exposed users counted.
5. Start it, wait for Firebase to call a leader, then roll out the winner.

Nothing is logged for people who turned off usage data in Settings > Privacy, because that turns Analytics off.

## Cleaning up

Once a variant wins, make it the plain code path, delete the `Experiment` and its branch, and stop the experiment
in the console.
