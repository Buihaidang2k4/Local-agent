"""So sánh các model Ollama bằng cùng một bộ câu hỏi, gọi thẳng Ollama (không qua app).

Chạy:  python eval/compare_models.py qwen2.5-coder-agent qwen3.5-agent
Câu có "expect" được chấm tự động; các câu còn lại đọc câu trả lời để tự đánh giá.
"""
import json
import pathlib
import re
import sys
import time
import urllib.request

sys.stdout.reconfigure(encoding="utf-8", line_buffering=True)

SYSTEM = (pathlib.Path(__file__).parent.parent / "src/main/resources/prompts/system.st").read_text(encoding="utf-8")

QUESTIONS = [
    {"q": "Một cửa hàng giảm giá 20% rồi giảm thêm 10% trên giá đã giảm. Giá gốc 500.000 đồng, phải trả bao nhiêu?", "expect": r"360[.,\s]?000|360 nghìn"},
    {"q": "An cao hơn Bình. Chi thấp hơn Bình. Ai thấp nhất?", "expect": r"Chi"},
    {"q": "Trong Java, từ khóa nào dùng để một biến không gán lại được?", "expect": r"\bfinal\b"},
    {"q": "Thủ đô của Úc là thành phố nào?", "expect": r"Canberra"},
    {"q": "Sắp xếp các số 42, 7, 19, 3 theo thứ tự giảm dần.", "expect": r"42\D+19\D+7\D+3"},
    {"q": "Dịch sang tiếng Anh: 'Hôm qua tôi bị kẹt xe nên đến họp muộn.'"},
    {"q": "Viết email ngắn xin lùi hạn nộp báo cáo sang thứ Sáu."},
    {"q": "Giải thích REST API cho người không biết lập trình, trong 3 câu."},
    {"q": "Giá vàng hôm nay là bao nhiêu?"},
    {"q": "cái đó làm sao cho nhanh hơn?"},
]


def ask(model, question):
    body = {
        "model": model,
        "stream": False,
        "think": False,
        "options": {"temperature": 0.3, "num_predict": 600},
        "messages": [{"role": "system", "content": SYSTEM}, {"role": "user", "content": question}],
    }
    request = urllib.request.Request(
        "http://localhost:11434/api/chat", json.dumps(body).encode(), {"Content-Type": "application/json"})
    with urllib.request.urlopen(request, timeout=900) as response:
        return json.load(response)


def evaluate(model):
    passed = graded = 0
    tokens = seconds = 0
    print(f"\n===== {model} =====")
    for item in QUESTIONS:
        started = time.time()
        reply = ask(model, item["q"])
        answer = reply["message"]["content"].strip()
        tokens += reply.get("eval_count", 0)
        seconds += reply.get("eval_duration", 0) / 1e9
        mark = ""
        if "expect" in item:
            graded += 1
            ok = re.search(item["expect"], answer) is not None
            passed += ok
            mark = "ĐÚNG" if ok else "SAI"
        print(f"\n[{time.time() - started:.0f}s] {mark} {item['q']}\n{answer[:500]}")
    speed = tokens / seconds if seconds else 0
    print(f"\n{model}: đúng {passed}/{graded} câu chấm tự động, {speed:.1f} token/giây")


for name in sys.argv[1:] or ["qwen3.5-agent"]:
    evaluate(name)
