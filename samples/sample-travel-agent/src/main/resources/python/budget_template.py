import json

# ===== 输入数据 =====
input_data = {
    "days": {{days}},
    "people": {{people}},
    "hotel_per_night": {{hotel_per_night}},
    "food_per_day_per_person": {{food_per_day_per_person}},
    "transportation": {{transportation}},
    "tickets": {{tickets}}
}

# ===== 计算逻辑 =====
hotel_total = input_data["days"] * input_data["hotel_per_night"]
food_total = (
    input_data["days"]
    * input_data["people"]
    * input_data["food_per_day_per_person"]
)
transportation_total = input_data["transportation"]
tickets_total = sum(t["price"] for t in input_data["tickets"])

total_budget = (
    hotel_total
    + food_total
    + transportation_total
    + tickets_total
)

per_person_budget = total_budget / input_data["people"]

# ===== 输出 =====
result = {
    "hotel_total": hotel_total,
    "food_total": food_total,
    "transportation_total": transportation_total,
    "tickets_total": tickets_total,
    "total_budget": total_budget,
    "per_person_budget": per_person_budget
}

print(json.dumps(result))
