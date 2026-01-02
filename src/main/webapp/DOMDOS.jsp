input.oninput = () => {
  output.innerHTML += input.value;
};


input.oninput = () => {
  output.textContent = input.value.slice(0, 100);
};



fetch("/users").then(r => r.json()).then(showAll);
fetch("/users?limit=50")
  .then(r => r.json())
  .then(showAll);
