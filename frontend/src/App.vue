<template>
  <div style="font-family: system-ui, sans-serif; padding: 24px; max-width: 980px; margin: auto;">
    <h1>HCT Options Engine</h1>
    <p>Supports <b>date strings</b> and <b>discrete dividends</b> on the American tree. Backend: <code>http://localhost:8080</code></p>

    <form @submit.prevent="submit">
      <fieldset style="border:1px solid #ddd; padding:12px; border-radius:8px; margin-bottom:14px;">
        <legend>Contract</legend>
        <div style="display:grid; grid-template-columns: repeat(3, 1fr); gap: 12px;">
          <label>Style
            <select v-model="form.style">
              <option>EUROPEAN</option>
              <option>AMERICAN</option>
            </select>
          </label>
          <label>Right
            <select v-model="form.right">
              <option>CALL</option>
              <option>PUT</option>
            </select>
          </label>
          <label>S (spot)
            <input v-model.number="form.S" type="number" step="0.0001">
          </label>
          <label>K (strike)
            <input v-model.number="form.K" type="number" step="0.0001">
          </label>
          <label>t (years) — leave blank if using dates
            <input v-model="tInput" type="number" step="0.000001" placeholder="e.g. 0.25">
          </label>
          <label>r (ccy)
            <input v-model.number="form.r" type="number" step="0.000001">
          </label>
          <label>q (ccy)
            <input v-model.number="form.q" type="number" step="0.000001">
          </label>
          <label>valuationDate (yyyy-mm-dd)
            <input v-model="form.valuationDate" type="text" placeholder="2025-10-11">
          </label>
          <label>expiryDate (yyyy-mm-dd)
            <input v-model="form.expiryDate" type="text" placeholder="2026-01-10">
          </label>
        </div>
      </fieldset>

      <fieldset style="border:1px solid #ddd; padding:12px; border-radius:8px; margin-bottom:14px;">
        <legend>Dividends (ex-dates)</legend>
        <div v-for="(d, idx) in dividends" :key="idx" style="display:grid; grid-template-columns: 1fr 1fr auto; gap: 12px; margin-bottom:8px;">
          <label>Amount
            <input v-model.number="d.amount" type="number" step="0.0001">
          </label>
          <label>exDate (yyyy-mm-dd)
            <input v-model="d.exDate" type="text" placeholder="2025-11-15">
          </label>
          <button type="button" @click="removeDividend(idx)">Remove</button>
        </div>
        <button type="button" @click="addDividend">Add Dividend</button>
      </fieldset>

      <fieldset style="border:1px solid #ddd; padding:12px; border-radius:8px;">
        <legend>Vol / Price</legend>
        <div style="display:grid; grid-template-columns: repeat(2, 1fr); gap: 12px;">
          <label>sigma (vol) — leave blank to solve IV
            <input v-model="sigmaInput" type="number" step="0.000001" placeholder="e.g. 0.20">
          </label>
          <label>marketPrice — required if sigma blank
            <input v-model="marketPriceInput" type="number" step="0.000001" placeholder="e.g. 10.50">
          </label>
        </div>
      </fieldset>

      <button style="margin-top:16px">Evaluate</button>
    </form>

    <div v-if="result" style="margin-top:20px; padding:12px; border:1px solid #ddd; border-radius:8px;">
      <h3>Result</h3>
      <pre>{{ result }}</pre>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'

const form = reactive({
  style: 'AMERICAN',
  right: 'CALL',
  S: 560,
  K: 550,
  t: null,
  r: 0.045,
  q: 0.0,
  valuationDate: '2025-10-11',
  expiryDate: '2026-01-10'
})

const dividends = ref([
  { amount: 1.54, exDate: '2025-11-15' },
  { amount: 1.54, exDate: '2025-12-20' }
])

const sigmaInput = ref('')
const marketPriceInput = ref('13.20')
const tInput = ref('') // leave blank to use dates
const result = ref(null)

function addDividend(){ dividends.value.push({ amount: 0.0, exDate: '' }) }
function removeDividend(i){ dividends.value.splice(i,1) }

async function submit() {
  const payload = {
    ...form,
    t: tInput.value === '' ? null : Number(tInput.value),
    sigma: sigmaInput.value === '' ? null : Number(sigmaInput.value),
    marketPrice: marketPriceInput.value === '' ? null : Number(marketPriceInput.value),
    dividends: dividends.value
  }
  const res = await fetch('http://localhost:8080/api/options/evaluate', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  })
  result.value = await res.json()
}
</script>

<style>
label { display: grid; gap: 4px; font-size: 14px; }
input, select { padding: 8px; border: 1px solid #ccc; border-radius: 6px; }
button { padding: 8px 12px; border: none; border-radius: 6px; background: #111; color:#fff; }
pre { white-space: pre-wrap; }
fieldset > legend { padding: 0 6px; color: #333; }
</style>
