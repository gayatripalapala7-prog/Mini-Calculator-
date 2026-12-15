
const display = document.getElementById("display");
const expression = document.getElementById("expression");

let current = "0";
let previous = null;
let operator = null;
let waitingForNext = false;

function updateDisplay() {
  display.textContent = current;
}

function inputNumber(number) {
  if (waitingForNext) {
    current = number;
    waitingForNext = false;
  } else {
    current = current === "0" ? number : current + number;
  }
  updateDisplay();
}

function inputDecimal() {
  if (waitingForNext) {
    current = "0.";
    waitingForNext = false;
  } else if (!current.includes(".")) {
    current += ".";
  }
  updateDisplay();
}

function calculate(a, b, op) {
  switch (op) {
    case "+": return a + b;
    case "−": return a - b;
    case "×": return a * b;
    case "÷": return b === 0 ? null : a / b;
    default: return b;
  }
}

function formatNumber(number) {
  if (!Number.isFinite(number)) return "Error";
  return String(Number(number.toPrecision(12)));
}

function chooseOperator(nextOperator) {
  const inputValue = Number(current);

  if (operator && !waitingForNext) {
    const result = calculate(previous, inputValue, operator);

    if (result === null) {
      current = "Cannot divide by zero";
      previous = null;
      operator = null;
      waitingForNext = true;
      updateDisplay();
      expression.textContent = "";
      return;
    }

    current = formatNumber(result);
    updateDisplay();
  } else {
    previous = inputValue;
  }

  previous = Number(current);
  operator = nextOperator;
  waitingForNext = true;
  expression.textContent = `${current} ${operator}`;
}

function showResult() {
  if (operator === null || previous === null) return;

  const secondValue = Number(current);
  const result = calculate(previous, secondValue, operator);

  expression.textContent = `${previous} ${operator} ${secondValue} =`;

  current = result === null ? "Cannot divide by zero" : formatNumber(result);
  previous = null;
  operator = null;
  waitingForNext = true;
  updateDisplay();
}

function clearAll() {
  current = "0";
  previous = null;
  operator = null;
  waitingForNext = false;
  expression.textContent = "";
  updateDisplay();
}

function backspace() {
  if (waitingForNext) return;
  current = current.length > 1 ? current.slice(0, -1) : "0";
  if (current === "-") current = "0";
  updateDisplay();
}

function percent() {
  const value = Number(current);
  current = formatNumber(value / 100);
  updateDisplay();
}

function toggleSign() {
  if (current === "0" || current === "Error") return;
  current = current.startsWith("-") ? current.slice(1) : "-" + current;
  updateDisplay();
}

document.querySelector(".keys").addEventListener("click", (event) => {
  const button = event.target.closest("button");
  if (!button) return;

  if (button.dataset.number !== undefined) {
    inputNumber(button.dataset.number);
  } else if (button.dataset.operator) {
    chooseOperator(button.dataset.operator);
  } else {
    switch (button.dataset.action) {
      case "clear": clearAll(); break;
      case "backspace": backspace(); break;
      case "percent": percent(); break;
      case "decimal": inputDecimal(); break;
      case "sign": toggleSign(); break;
      case "equals": showResult(); break;
    }
  }
});


document.addEventListener("keydown", (event) => {
  const key = event.key;

  // Ignore keyboard shortcuts using Ctrl, Alt or Command
  if (event.ctrlKey || event.altKey || event.metaKey) return;

  // Number keys (top row and number pad)
  if (/^[0-9]$/.test(key)) {
    event.preventDefault();
    inputNumber(key);
    return;
  }

  // Decimal point
  if (key === "." || key === "Decimal") {
    event.preventDefault();
    inputDecimal();
    return;
  }

  // Arithmetic operators
  const operators = {
    "+": "+",
    "-": "−",
    "*": "×",
    "/": "÷"
  };

  if (operators[key]) {
    event.preventDefault();
    chooseOperator(operators[key]);
    return;
  }

  // Calculate result
  if (key === "Enter" || key === "=") {
    event.preventDefault();
    showResult();
    return;
  }

  // Clear calculator
  if (key === "Escape" || key === "Delete") {
    event.preventDefault();
    clearAll();
    return;
  }

  // Backspace
  if (key === "Backspace") {
    event.preventDefault();
    backspace();
    return;
  }

  // Percentage
  if (key === "%") {
    event.preventDefault();
    percent();
  }
});
