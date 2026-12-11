# Mini Companion

An Android app mockup for miniature painters and builders. The user picks a model (for example, a Space Marines Intercessors kit), and the app recommends third-party parts, paints, tools and brushes, and painting tutorials for that model, filtered by what is sold in the user's country.

**Status:** HW 1, interactive mockup. The screens are clickable and behave like the real app, but all data is hardcoded sample data and nothing connects to a backend, shops or YouTube.

## The idea

Building and painting miniatures involves choosing among many products from different companies, and the information is scattered across forums, shop sites and videos. A hobbyist often has to work out by hand:

- which third-party conversion parts actually fit a kit,
- which paints achieve a given look, and which cheaper brands can replace the expensive ones,
- which of those paints are sold in their country, and whether it is worth ordering from overseas,
- which tutorials show how to paint the model they are working on.

Mini Companion puts those answers in one place, starting from the model.

### What makes it different

Many existing hobby apps are paint-conversion charts, collection trackers, or shop catalogs. This app is built around the recommendation: starting from one model, it ranks compatible parts, paints with cheaper alternatives, and tutorials, and it explains each suggestion. (This comparison is based on a quick look at the category and should be checked against the app stores.)

## Recommender system

The app is a **recommender system**. For each candidate item (a part, paint, tool, brush) it estimates how useful that item is for the user's chosen model.

**Mockup scoring** (`Recommender.kt`):

```
match = 0.5 * compatibility + 0.3 * fit with the planned paint scheme + 0.2 * popularity
```

Each input is a 0 to 100 value. Items are then filtered by region (unless "Include overseas shops" is on) and ranked by score. The result is shown as a percentage with a label (Great fit, Good fit, Possible fit) and a one-line reason, and low-confidence items carry a warning, such as a scale check.

In the mockup the three inputs are made-up numbers in `Data.kt`. In a real version they would come from:

| Input | Real data source (planned) |
|---|---|
| Compatibility | Community and manually tagged data on which parts fit which kits, plus manufacturer information |
| Scheme fit | The user's chosen colour scheme, matched to paint recipes and tagged paint colours |
| Popularity | How often other users choose the item for the same model, plus feedback |
| Price and availability | Retailer product feeds by country |
| Tutorials | YouTube Data API, ranked by relevance to the model |

**Cold start:** a new user has no history, but the app can still recommend using item attributes (the model's compatible parts, its typical paint scheme), so the first screen is useful without any personalization.

**Learning from feedback:** each recommendation has "Useful? Yes / Not for me" buttons. In the mockup they only change how the item looks. In the real app they would feed back into the scores.

## Screens

1. **Models tab:** browse by company (Games Workshop, Warlord Games), heart the models you like, and set where you shop: country, currency (euro, dollar, pound), overseas shops on or off, and theme (system, light, dark).
2. **Model screen** (tap "Get recommendations"), with four tabs:
   - **Parts:** third-party bits (Kromlech, Archie's Forge), with match scores and warnings.
   - **Paints:** choose a colour scheme (two per model). Each paint has a colour circle, a Games Workshop option and a cheaper alternative from another brand, with the saving.
   - **Tools and brushes:** Games Workshop, Army Painter, Green Stuff World.
   - **Tutorials:** open a YouTube search inside the app.
   Every item has "Add to basket" and "Useful? Yes / Not for me" buttons.
3. **Favourites tab:** the models you hearted.
4. **Basket tab:** your hobby shopping checklist. Tick items off, see what is still to buy, and clear what you have.
5. **First-run intro:** a short walkthrough of how the app works and the basic hobby terms. It can be replayed from the settings card.

Country, currency, theme, favourites and the basket are saved on the device.

<!-- Add screenshots to MiniatureCompanion/screenshots/ and uncomment:
![Models screen](MiniatureCompanion/screenshots/models.png)
![Paints screen](MiniatureCompanion/screenshots/paints.png)
-->

## Run it

Requirements: Android Studio (built with Rabbit 2), Kotlin, Jetpack Compose, minimum SDK 24.

1. Clone the repo.
2. In Android Studio, choose **Open** and select the `MiniatureCompanion` folder inside the repo (not the repo root).
3. Let Gradle sync finish.
4. Select an emulator (for example a Pixel) or a connected Android phone and press Run.

The tutorial videos need an internet connection (the app declares the INTERNET permission).

## Project structure

```
README.md
index.html                         browser preview of the mockup
MiniatureCompanion/                the Android Studio project
  app/src/main/java/.../
    MainActivity.kt                Compose UI: tabs, screens, cards, intro, video
    Data.kt                        Sample data: models, schemes, products, brands
    Recommender.kt                 Scoring, region filtering and ranking
    Store.kt                       Saved settings, favourites, basket, currency
  app/src/main/res/drawable/
    ic_launcher_*.xml              App icon
```

## Limitations of the mockup

- All product names, prices, availability and scores are illustrative sample data and may not match real products. Paint colour circles are approximate.
- Only four models, two schemes per model and a handful of items per scheme are included.
- The scoring inputs are hardcoded, not learned.
- Exchange rates are fixed sample values, not live.
- The "Useful?" buttons only change how an item looks and are not saved.
- Tutorial buttons open a YouTube search inside the app, not a chosen video. In the full app these would be specific videos.

## Possible next steps

- Real product and compatibility data, with a backend.
- A user profile (owned models, armies, budget) and learned recommendations.
- Saved projects, shopping lists and a paint collection that stops recommending what the user already owns.
- Evaluation of the recommender, for example how often users accept suggestions.

## AI use

The mockup was created with the help of Claude (Anthropic), as the assignment requires.
