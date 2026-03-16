// ============================================
// TRANSACTIONS.JS — UI only, no business logic
// All form submission is handled by Spring Boot
// ============================================

const expenseCategories = [
  { value: 'HOUSING',       label: 'Housing' },
  { value: 'FOOD',          label: 'Food' },
  { value: 'TRANSPORT',     label: 'Transport' },
  { value: 'ENTERTAINMENT', label: 'Entertainment' },
  { value: 'HEALTH',        label: 'Health' },
  { value: 'OTHER',         label: 'Other' },
];

const incomeCategories = [
  { value: 'SALARY',     label: 'Salary' },
  { value: 'FREELANCE',  label: 'Freelance' },
  { value: 'INVESTMENT', label: 'Investment' },
  { value: 'GIFT',       label: 'Gift' },
];

const btnExpense   = document.querySelector('.type-btn[value="EXPENSE"]');
const btnIncome    = document.querySelector('.type-btn[value="INCOME"]');
const select       = document.getElementById('category');
const hiddenType   = document.getElementById('selectedType');

function setType(type) {
  // Update hidden input so Spring receives the correct type on submit
  hiddenType.value = type;

  // Update button highlight
  if (type === 'EXPENSE') {
    btnExpense.classList.add('active-expense');
    btnExpense.classList.remove('active-income');
    btnIncome.classList.remove('active-expense', 'active-income');
  } else {
    btnIncome.classList.add('active-income');
    btnIncome.classList.remove('active-expense');
    btnExpense.classList.remove('active-expense', 'active-income');
  }

  // Swap category options
  const cats = type === 'EXPENSE' ? expenseCategories : incomeCategories;
  select.innerHTML = '<option value="">Select category</option>';
  cats.forEach(cat => {
    const opt = document.createElement('option');
    opt.value = cat.value;
    opt.textContent = cat.label;
    select.appendChild(opt);
  });
}

// Toggle on click — no form submit, just UI update
btnExpense.addEventListener('click', () => setType('EXPENSE'));
btnIncome.addEventListener('click',  () => setType('INCOME'));

// Default state on page load
setType('EXPENSE');