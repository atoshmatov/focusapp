// Slide data: one template, 8 slides. Phones: {img, x, y, rot, scale} (x,y = centre of phone in 1080x1920 canvas).
const SLIDES = [
  { theme:'sage',  t:{uz:"Diqqatni jamla, kunni boshqar", ru:"Сфокусируйся и управляй днём", en:"Focus. Plan your day."},
    phones:[{img:'01-dashboard',x:540,y:1150,rot:-4,scale:1.0}] },
  { theme:'ivory', t:{uz:"Pomodoro — har daqiqa daraxtga aylanadi", ru:"Помодоро: каждая минута растит дерево", en:"Every focused minute grows a tree"},
    phones:[{img:'03-focus-timer',x:540,y:1130,rot:-6,scale:1.04}] },
  { theme:'mint',  t:{uz:"Odat qur, ketma-ketlikni saqla", ru:"Привычки и серии без пропусков", en:"Build habits. Keep your streak."},
    phones:[{img:'02-habits',x:540,y:1190,rot:0,scale:1.08}] },
  { theme:'sage2', t:{uz:"Vazifalar — fokus bilan bir joyda", ru:"Задачи рядом с фокусом", en:"Tasks linked to your focus"},
    phones:[{img:'04-tasks',x:560,y:1130,rot:6,scale:1.04}] },
  { theme:'ivory2',t:{uz:"Mahallang sen bilan o'sadi", ru:"Твоя махалля растёт вместе с тобой", en:"Your mahalla grows with you"},
    phones:[{img:'05-mahalla',x:540,y:1170,rot:-5,scale:1.06}] },
  { theme:'mint2', t:{uz:"Taraqqiyotingni ko'r", ru:"Смотри свой прогресс", en:"See your progress"},
    phones:[{img:'06-stats-calendar',x:540,y:1180,rot:0,scale:1.08}] },
  { theme:'sage',  t:{uz:"Yutuqlar va rag'bat", ru:"Достижения и мотивация", en:"Achievements that motivate"},
    phones:[{img:'06-stats-calendar',x:300,y:1260,rot:-8,scale:.78,back:true},{img:'07-achievements',x:610,y:1130,rot:5,scale:1.0}] },
  { theme:'dark',  t:{uz:"Palitralar va tungi rejim", ru:"Палитры и тёмная тема", en:"Palettes & dark mode"},
    phones:[{img:'08-settings-palettes',x:270,y:1260,rot:-7,scale:.84,back:true},{img:'10-dashboard-dark',x:650,y:1140,rot:5,scale:.94}] },
];
