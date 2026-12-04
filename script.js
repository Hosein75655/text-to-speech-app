const loginScreen = document.getElementById('login-screen');
const mainScreen = document.getElementById('main-screen');
const loginBtn = document.getElementById('login-btn');
const logoutBtn = document.getElementById('logout-btn');
const speakBtn = document.getElementById('speak-btn');
const textInput = document.getElementById('text-input');
const statusMessage = document.getElementById('status-message');

// ورود به برنامه با لمس کلید
loginBtn.addEventListener('click', () => {
    loginScreen.classList.remove('active');
    mainScreen.classList.add('active');
});

// خروج از برنامه
logoutBtn.addEventListener('click', () => {
    mainScreen.classList.remove('active');
    loginScreen.classList.add('active');
});

// قابلیت تبدیل متن به صوت (Text-to-Speech)
speakBtn.addEventListener('click', () => {
    const text = textInput.value.trim();

    if (!text) {
        statusMessage.textContent = 'لطفاً ابتدا متنی را در کادر بنویسید!';
        return;
    }

    // بررسی پشتیبانی مرورگر از Speech Synthesis
    if ('speechSynthesis' in window) {
        // متوقف کردن صداهای در حال پخش قبلی
        window.speechSynthesis.cancel();

        const utterance = new SpeechSynthesisUtterance(text);
        utterance.lang = 'fa-IR'; // تنظیم زبان به فارسی
        utterance.rate = 1.0;     // سرعت خواندن
        utterance.pitch = 1.0;    // زیر و بم صدا

        statusMessage.textContent = 'در حال خواندن متن توسط گوینده...';

        utterance.onend = () => {
            statusMessage.textContent = 'پخش صوت به پایان رسید!';
        };

        utterance.onerror = () => {
            statusMessage.textContent = 'خطا در تولید صوت رخ داد.';
        };

        window.speechSynthesis.speak(utterance);
    } else {
        statusMessage.textContent = 'مرورگر شما از تبدیل متن به صوت پشتیبانی نمی‌کند.';
    }
});
