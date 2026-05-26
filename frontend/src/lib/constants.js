export const POST_TYPES = [
  { value: 'GRIEVANCE', label_en: 'Grievance', label_ta: 'குறை', color: 'bg-primary-100 text-primary-800' },
  { value: 'APPRECIATION', label_en: 'Appreciation', label_ta: 'பாராட்டு', color: 'bg-emerald-100 text-emerald-800' },
];

// Enum values MUST match backend PostCategory exactly:
// ROADS, WATER, HEALTHCARE, EDUCATION, LAW_ORDER, ELECTRICITY, OTHER
export const POST_CATEGORIES = [
  { value: 'ROADS', label_en: 'Roads', label_ta: 'சாலைகள்', color: 'bg-blue-100 text-blue-800' },
  { value: 'WATER', label_en: 'Water', label_ta: 'தண்ணீர்', color: 'bg-cyan-100 text-cyan-800' },
  { value: 'HEALTHCARE', label_en: 'Healthcare', label_ta: 'சுகாதாரம்', color: 'bg-pink-100 text-pink-800' },
  { value: 'EDUCATION', label_en: 'Education', label_ta: 'கல்வி', color: 'bg-indigo-100 text-indigo-800' },
  { value: 'LAW_ORDER', label_en: 'Law & Order', label_ta: 'சட்டம் & ஒழுங்கு', color: 'bg-orange-100 text-orange-800' },
  { value: 'ELECTRICITY', label_en: 'Electricity', label_ta: 'மின்சாரம்', color: 'bg-yellow-100 text-yellow-800' },
  { value: 'OTHER', label_en: 'Other', label_ta: 'மற்றவை', color: 'bg-gray-100 text-gray-800' },
];

export const POST_STATUSES = [
  { value: 'OPEN', label_en: 'Open', label_ta: 'திறந்த', color: 'bg-blue-100 text-blue-800' },
  { value: 'ACKNOWLEDGED', label_en: 'Acknowledged', label_ta: 'ஏற்றுக்கொள்ளப்பட்டது', color: 'bg-amber-100 text-amber-800' },
  { value: 'RESOLVED', label_en: 'Resolved', label_ta: 'தீர்க்கப்பட்டது', color: 'bg-emerald-100 text-emerald-800' },
  { value: 'CLOSED', label_en: 'Closed', label_ta: 'மூடப்பட்டது', color: 'bg-gray-200 text-gray-800' },
];

export const USER_ROLES = ['USER', 'MODERATOR', 'ADMIN'];

// Enum values MUST match backend FlagReason exactly:
// SPAM, ABUSE, MISINFORMATION, OFF_TOPIC, OTHER
export const FLAG_REASONS = [
  { value: 'SPAM', label_en: 'Spam', label_ta: 'ஸ்பேம்' },
  { value: 'ABUSE', label_en: 'Abusive language', label_ta: 'தவறான வார்த்தைகள்' },
  { value: 'MISINFORMATION', label_en: 'Misinformation', label_ta: 'தவறான தகவல்' },
  { value: 'OFF_TOPIC', label_en: 'Off-topic', label_ta: 'தொடர்பற்றது' },
  { value: 'OTHER', label_en: 'Other', label_ta: 'மற்றவை' },
];

export const PAGE_SIZE_DEFAULT = 10;
