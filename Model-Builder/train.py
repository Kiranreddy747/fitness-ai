import pandas as pd
from sklearn.compose import ColumnTransformer
from sklearn.pipeline import Pipeline
from sklearn.preprocessing import OneHotEncoder
from sklearn.ensemble import RandomForestClassifier
from sklearn2pmml import sklearn2pmml, PMMLPipeline

# 1.  Fake but believable data (50 rows so we do not need to download anything)
data = {
    "age": [20, 22, 24, 26, 28]*10,
    "weight": [60, 70, 80, 90, 100]*10,
    "goal": ["weight-loss", "strength", "weight-loss", "strength", "maintenance"]*10,
    "recommended": ["Burpees", "Squats", "Burpees", "Squats", "Yoga"]*10
}
df = pd.DataFrame(data)

# 2.  Build a pipeline that turns text "goal" into numbers, then a forest of trees
categorical = ["goal"]
numeric = ["age", "weight"]
pre = ColumnTransformer(
    transformers=[
        ("cat", OneHotEncoder(), categorical),
        ("num", "passthrough", numeric)
    ])
clf = RandomForestClassifier(n_estimators=10, random_state=42)
pipe = PMMLPipeline([("prep", pre), ("model", clf)])

# 3.  Train
pipe.fit(df[categorical + numeric], df["recommended"])

# 4.  Export to file that Java can read
sklearn2pmml(pipe, "model.pmml", with_repr=True)
print("model.pmml created!")