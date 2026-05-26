/**
 * Hardcoded centroid coordinates for ~20 well-known Tamil Nadu Legislative Assembly Constituencies.
 * Maps constituency number (1-234) to [lat, lng].
 * For constituencies not listed here, callers should use TN_CENTER as a fallback.
 *
 * Note: These are approximate coordinates intended for MVP marker placement on a map.
 * Real polygon geometry is out of scope for the MVP.
 */
export const TN_CENTER = [11.1271, 78.6569];

export const constituencyCentroids = {
  1: [13.1746, 79.6105],   // Gummidipoondi
  2: [13.2167, 79.9333],   // Ponneri
  3: [13.1929, 80.0628],   // Tiruttani area
  10: [13.0827, 80.2707],  // Chennai (Royapuram)
  16: [13.0418, 80.2341],  // Chennai (Triplicane)
  20: [13.0067, 80.2206],  // Chennai (Mylapore)
  30: [12.9249, 80.1000],  // Tambaram
  50: [12.6819, 79.9740],  // Cheyyar / Tindivanam belt
  79: [11.6643, 78.1460],  // Salem area
  90: [11.4102, 78.6900],  // Attur
  100: [10.9601, 78.0766], // Tiruchirappalli (West)
  110: [10.7905, 78.7047], // Tiruchirappalli (East)
  120: [10.7672, 79.1306], // Thanjavur
  130: [10.3833, 78.8167], // Pudukkottai
  140: [10.0104, 78.4729], // Madurai Central
  150: [9.9252, 78.1198],  // Madurai (West)
  160: [9.5680, 77.9624],  // Aruppukottai
  175: [9.2647, 79.3119],  // Ramanathapuram
  190: [8.7642, 78.1348],  // Thoothukkudi
  210: [8.7139, 77.7567],  // Tirunelveli
  220: [8.5241, 77.5763],  // Nagercoil
  234: [8.0883, 77.5385],  // Kanyakumari
};

export function getCentroidForConstituency(number) {
  return constituencyCentroids[number] || TN_CENTER;
}
