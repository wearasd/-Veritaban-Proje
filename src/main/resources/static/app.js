// Modelin beklediği 25 girdi alanını ve form bölümlerini tanımlar.
const sections = [
  {
    title: "Müşteri profili",
    fields: [
      { name: "musteri_id", label: "Müşteri numarası", suffix: "otomatik", type: "text", value: "", wide: true, readonly: true, pattern: "TC[0-9]{11}" },
      { name: "yas", label: "Yaş", type: "number", min: 18, max: 100, value: 35 },
      { name: "cinsiyet", label: "Cinsiyet", type: "select", options: ["E", "K"] },
      { name: "sehir", label: "Şehir", type: "select", options: ["İstanbul", "Ankara", "İzmir", "Bursa", "Antalya", "Adana", "Kocaeli", "Konya", "Kayseri", "Gaziantep", "Samsun", "Trabzon", "Eskişehir", "Denizli", "Mersin", "Muğla", "Sakarya", "Manisa", "Balıkesir", "Aydın", "Çanakkale", "Hatay", "Malatya", "Erzurum", "Diyarbakır", "Şanlıurfa", "Mardin", "Van", "Ordu", "Kahramanmaraş"] },
      { name: "egitim_durumu", label: "Eğitim durumu", type: "select", options: ["Lisans", "Önlisans", "Lise", "Lisansüstü", "İlköğretim"] },
      { name: "calisma_durumu", label: "Çalışma durumu", type: "select", options: ["Maaşlı", "Serbest", "Ticari", "Emekli", "Pasif_Gelir"] },
      { name: "sektor", label: "Sektör", type: "select", options: ["Finans", "Teknoloji", "Kamu", "Sağlık", "Eğitim", "Hizmet", "Özel_Sektör", "Tarım", "Ticaret", "Üretim"] },
      { name: "calisma_suresi_yil", label: "Çalışma süresi", suffix: "yıl", type: "number", min: 0, step: .1, value: 8 },
      { name: "banka_musterilik_suresi_ay", label: "Banka müşteriliği", suffix: "ay", type: "number", min: 0, value: 96 }
    ]
  },
  {
    title: "Gelir, kredi ve borç",
    fields: [
      { name: "aylik_gelir_tl", label: "Aylık gelir", suffix: "TL", type: "number", min: 0, step: .01, value: 65000 },
      { name: "kredi_skoru", label: "Kredi skoru", suffix: "300–900", type: "number", min: 300, max: 900, value: 740 },
      { name: "kredi_gecmisi_yil", label: "Kredi geçmişi", suffix: "yıl", type: "number", min: 0, step: .1, value: 10 },
      { name: "kredi_tutari_tl", label: "Talep edilen kredi", suffix: "TL", type: "number", min: 0, step: .01, value: 220000 },
      { name: "kredi_vadesi_ay", label: "Kredi vadesi", suffix: "ay", type: "number", min: 0, max: 360, value: 36 },
      { name: "aylik_kredi_odemesi_tl", label: "Aylık kredi ödemesi", suffix: "TL", type: "number", min: 0, step: .01, value: 8200 },
      { name: "toplam_borc_tl", label: "Toplam borç", suffix: "TL", type: "number", min: 0, step: .01, value: 95000 },
      { name: "borc_gelir_orani", label: "Borç / gelir oranı", suffix: "oran", type: "number", min: 0, step: .001, value: .24 },
      { name: "aylik_borc_odeme_orani", label: "Aylık borç ödeme oranı", suffix: "oran", type: "number", min: 0, step: .001, value: .16 }
    ]
  },
  {
    title: "Kart ve ödeme davranışı",
    fields: [
      { name: "kredi_karti_limiti_tl", label: "Kart limiti", suffix: "TL", type: "number", min: 0, step: .01, value: 120000 },
      { name: "kredi_karti_kullanim_orani", label: "Kart kullanım oranı", suffix: "%", type: "number", min: 0, step: .01, value: 22 },
      { name: "kredi_karti_borcu_tl", label: "Kart borcu", suffix: "TL", type: "number", min: 0, step: .01, value: 26400 },
      { name: "gec_odeme_sayisi_12_ay", label: "Geç ödeme", suffix: "son 12 ay", type: "number", min: 0, max: 12, value: 0 },
      { name: "maksimum_gecikme_gunu", label: "En uzun gecikme", suffix: "gün", type: "number", min: 0, value: 0 },
      { name: "son_12_ay_odeme_orani", label: "Ödeme düzeni oranı", suffix: "oran", type: "number", min: 0, step: .001, value: 1.05 },
      { name: "aktif_urun_sayisi", label: "Aktif banka ürünü", suffix: "adet", type: "number", min: 0, value: 4 },
      { name: "dijital_bankacilik_kullanim_skoru", label: "Dijital kullanım skoru", suffix: "0–100", type: "number", min: 0, max: 100, value: 82 }
    ]
  }
];

const numericFields = new Set(sections.flatMap(section => section.fields).filter(field => field.type === "number").map(field => field.name));
const form = document.querySelector("#risk-form");
const formSections = document.querySelector("#form-sections");
const submitButton = document.querySelector("#submit-button");
const resultEmpty = document.querySelector("#result-empty");
const resultContent = document.querySelector("#result-content");
const resultError = document.querySelector("#result-error");

// Tanımlı şemaya göre HTML form alanlarını dinamik olarak oluşturur.
function buildForm() {
  formSections.innerHTML = sections.map((section, sectionIndex) => `
    <section class="form-section">
      <div class="section-title"><span class="section-number">${sectionIndex + 1}</span><h3>${section.title}</h3></div>
      <div class="field-grid">
        ${section.fields.map(field => `
          <div class="field ${field.wide ? "wide" : ""}">
            <label for="${field.name}"><span>${field.label}</span>${field.suffix ? `<small>${field.suffix}</small>` : ""}</label>
            ${field.type === "select"
              ? `<select id="${field.name}" name="${field.name}" required>${field.options.map(option => `<option value="${option}">${option}</option>`).join("")}</select>`
              : `<input id="${field.name}" name="${field.name}" type="${field.type}" value="${field.value ?? ""}" ${field.min !== undefined ? `min="${field.min}"` : ""} ${field.max !== undefined ? `max="${field.max}"` : ""} ${field.step !== undefined ? `step="${field.step}"` : ""} ${field.pattern ? `pattern="${field.pattern}"` : ""} ${field.readonly ? "readonly" : ""} required>`}
          </div>`).join("")}
      </div>
    </section>`).join("");
}

const randomInt = (min, max) => Math.floor(Math.random() * (max - min + 1)) + min;
const randomFloat = (min, max, digits = 2) => Number((Math.random() * (max - min) + min).toFixed(digits));
const randomItem = items => items[randomInt(0, items.length - 1)];
const roundTo = (value, step = 100) => Math.round(value / step) * step;

function randomCustomerId() {
  let digits = String(randomInt(1, 9));
  for (let index = 1; index < 11; index += 1) digits += randomInt(0, 9);
  return `TC${digits}`;
}

// Hızlı test ve demo için tutarlı, rastgele bir müşteri başvurusu üretir.
function createRandomApplication() {
  const age = randomInt(18, 75);
  const monthlyIncome = roundTo(randomInt(18000, 180000), 500);
  const employmentYears = Math.min(randomFloat(0, 35, 1), Math.max(0, age - 18));
  const creditHistory = Math.min(randomFloat(0, 30, 1), Math.max(0, age - 18));
  const creditScore = randomInt(300, 900);
  const cardLimit = roundTo(monthlyIncome * randomFloat(.5, 3.2), 500);
  const cardUsage = randomFloat(4, 98, 1);
  const cardDebt = roundTo(cardLimit * cardUsage / 100, 100);
  const creditAmount = roundTo(randomInt(50000, 900000), 1000);
  const term = randomItem([12, 18, 24, 36, 48, 60, 72, 84, 120]);
  const monthlyPayment = roundTo((creditAmount / term) * randomFloat(1.08, 1.45), 50);
  const otherDebt = roundTo(monthlyIncome * randomFloat(0, 8), 500);
  const totalDebt = cardDebt + otherDebt;
  const debtIncomeRatio = Number((totalDebt / Math.max(monthlyIncome * 12, 1)).toFixed(3));
  const monthlyDebtRatio = Number(((monthlyPayment + cardDebt * .05) / monthlyIncome).toFixed(3));
  const latePayments = creditScore > 700 ? randomInt(0, 2) : creditScore > 520 ? randomInt(0, 6) : randomInt(3, 12);
  const maximumDelay = latePayments === 0 ? 0 : randomInt(3, Math.min(120, latePayments * 14 + 12));
  const paymentRatio = Number(Math.max(.2, Math.min(1.1, 1.08 - latePayments * .055 + randomFloat(-.08, .05))).toFixed(3));

  return {
    musteri_id: randomCustomerId(),
    yas: age,
    cinsiyet: randomItem(["E", "K"]),
    sehir: randomItem(sections[0].fields.find(field => field.name === "sehir").options),
    egitim_durumu: randomItem(sections[0].fields.find(field => field.name === "egitim_durumu").options),
    calisma_durumu: randomItem(sections[0].fields.find(field => field.name === "calisma_durumu").options),
    sektor: randomItem(sections[0].fields.find(field => field.name === "sektor").options),
    aylik_gelir_tl: monthlyIncome,
    calisma_suresi_yil: employmentYears,
    kredi_gecmisi_yil: creditHistory,
    kredi_skoru: creditScore,
    kredi_karti_limiti_tl: cardLimit,
    kredi_karti_kullanim_orani: cardUsage,
    kredi_karti_borcu_tl: cardDebt,
    kredi_tutari_tl: creditAmount,
    kredi_vadesi_ay: term,
    aylik_kredi_odemesi_tl: monthlyPayment,
    toplam_borc_tl: totalDebt,
    borc_gelir_orani: debtIncomeRatio,
    gec_odeme_sayisi_12_ay: latePayments,
    maksimum_gecikme_gunu: maximumDelay,
    son_12_ay_odeme_orani: paymentRatio,
    aylik_borc_odeme_orani: monthlyDebtRatio,
    banka_musterilik_suresi_ay: randomInt(1, Math.max(1, Math.min(360, (age - 18) * 12))),
    aktif_urun_sayisi: randomInt(1, 8),
    dijital_bankacilik_kullanim_skoru: randomInt(0, 100)
  };
}

function setRandomApplication({ notify = true } = {}) {
  Object.entries(createRandomApplication()).forEach(([name, value]) => {
    const control = form.elements.namedItem(name);
    if (control) control.value = value;
  });
  if (notify) {
    showToast("Yeni random müşteri verisi oluşturuldu.");
    const randomButton = document.querySelector("#random-button");
    if (randomButton) {
      const buttonLabel = randomButton.querySelector("span");
      randomButton.classList.add("generated");
      buttonLabel.textContent = "Oluşturuldu ✓";
      setTimeout(() => {
        randomButton.classList.remove("generated");
        buttonLabel.textContent = "Random oluştur";
      }, 900);
    }
  }
}

function formPayload() {
  const payload = Object.fromEntries(new FormData(form).entries());
  numericFields.forEach(name => { payload[name] = Number(payload[name]); });
  return payload;
}

function setResultState(state) {
  resultEmpty.classList.toggle("hidden", state !== "empty");
  resultContent.classList.toggle("hidden", state !== "success");
  resultError.classList.toggle("hidden", state !== "error");
}

function showResult(data) {
  const probability = data.temerrut_olasiligi_yuzde;
  const high = data.temerrut_tahmini === 1;
  const gauge = document.querySelector("#risk-gauge");
  gauge.style.setProperty("--risk", probability);
  gauge.style.setProperty("--gauge-color", high ? "#b85046" : "#2c806b");
  document.querySelector("#risk-value").textContent = `${probability.toLocaleString("tr-TR", { maximumFractionDigits: 2 })}%`;
  document.querySelector("#decision-text").textContent = high ? "Yüksek risk · Başvuru reddi" : "Düşük risk · Başvuru onayı";
  document.querySelector("#decision-icon").textContent = high ? "!" : "✓";
  document.querySelector("#decision-box").classList.toggle("high", high);
  document.querySelector("#result-customer").textContent = data.musteri_id;
  document.querySelector("#result-id").textContent = `#${data.tahmin_id}`;
  setResultState("success");
  document.querySelector("#result-card").scrollIntoView({ behavior: "smooth", block: "center" });
}

// Form verilerini JSON'a çevirip POST /api/predict ucuna gönderir.
async function submitForm(event) {
  event.preventDefault();
  if (!form.reportValidity()) return;
  submitButton.disabled = true;
  submitButton.querySelector("span").textContent = "Model değerlendiriyor…";
  try {
    const response = await fetch("/api/predict", { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(formPayload()) });
    const data = await response.json();
    if (!response.ok) throw new Error(data.detail || "Sunucu isteği tamamlayamadı.");
    showResult(data);
    await loadHistory();
  } catch (error) {
    document.querySelector("#error-message").textContent = error.message;
    setResultState("error");
  } finally {
    submitButton.disabled = false;
    submitButton.querySelector("span").textContent = "Risk analizini başlat";
  }
}

// GET /api/health üzerinden API ve PostgreSQL bağlantı durumunu günceller.
async function checkSystem() {
  const state = document.querySelector("#system-state");
  try {
    const response = await fetch("/api/health");
    if (!response.ok) throw new Error();
    const data = await response.json();
    const online = data.veritabani === "bağlı";
    state.className = `system-state ${online ? "online" : "partial"}`;
    state.querySelector("strong").textContent = online ? "Tüm sistemler aktif" : "API aktif · DB bekleniyor";
  } catch {
    state.className = "system-state partial";
    state.querySelector("strong").textContent = "Sistem yanıt vermiyor";
  }
}

const currency = value => new Intl.NumberFormat("tr-TR", { style: "currency", currency: "TRY", maximumFractionDigits: 0 }).format(value);

// PostgreSQL'e kaydedilmiş son tahminleri GET /api/history üzerinden tabloya yükler.
async function loadHistory() {
  const tbody = document.querySelector("#history-body");
  tbody.innerHTML = `<tr><td colspan="7" class="empty-row">Kayıtlar yükleniyor…</td></tr>`;
  try {
    const response = await fetch("/api/history?limit=8");
    if (!response.ok) throw new Error();
    const { kayitlar } = await response.json();
    if (!kayitlar.length) {
      tbody.innerHTML = `<tr><td colspan="7" class="empty-row">Henüz kaydedilmiş tahmin yok.</td></tr>`;
      return;
    }
    tbody.innerHTML = kayitlar.map(item => {
      const high = item.tahmin_edilen_temerrut === 1;
      const date = new Date(item.olusturma_zamani).toLocaleString("tr-TR", { dateStyle: "short", timeStyle: "short" });
      return `<tr>
        <td><strong>#${item.tahmin_id}</strong></td><td>${item.musteri_id}</td><td>${item.kredi_skoru}</td>
        <td>${currency(item.kredi_tutari_tl)}</td><td><span class="risk-badge ${high ? "high" : ""}">%${item.temerrut_olasiligi_yuzde}</span></td>
        <td>${high ? "Red" : "Onay"}</td><td>${date}</td>
      </tr>`;
    }).join("");
  } catch {
    tbody.innerHTML = `<tr><td colspan="7" class="empty-row">PostgreSQL bağlantısı kurulduğunda tahmin geçmişi burada görünecek.</td></tr>`;
  }
}

let toastTimer;
function showToast(message) {
  const toast = document.querySelector("#toast");
  toast.textContent = message;
  toast.classList.add("visible");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => toast.classList.remove("visible"), 2600);
}

buildForm();
setRandomApplication({ notify: false });
form.addEventListener("submit", submitForm);
document.querySelector("#refresh-history").addEventListener("click", loadHistory);
document.querySelector("#retry-button").addEventListener("click", () => { setResultState("empty"); form.scrollIntoView({ behavior: "smooth" }); });
document.querySelector("#menu-button").addEventListener("click", event => {
  const sidebar = document.querySelector(".sidebar");
  sidebar.classList.toggle("open");
  event.currentTarget.setAttribute("aria-expanded", sidebar.classList.contains("open"));
});
document.querySelectorAll(".side-nav a").forEach(link => link.addEventListener("click", () => document.querySelector(".sidebar").classList.remove("open")));

checkSystem();
loadHistory();
