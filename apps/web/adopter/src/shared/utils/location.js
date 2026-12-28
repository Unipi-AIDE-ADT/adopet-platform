const PERMISSION_DENIED = 1

// Two decimals are about 1 km: enough for a distance filter, without sending the exact address.
const round = (degrees) => Math.round(degrees * 100) / 100

/** Asks the browser where the user is. The browser asks the user for permission first. */
export function currentPlace() {
  return new Promise((resolve, reject) => {
    if (!navigator.geolocation) {
      reject(new Error('This browser cannot share your location.'))
      return
    }
    navigator.geolocation.getCurrentPosition(
      ({ coords }) => resolve({ lat: round(coords.latitude), lng: round(coords.longitude) }),
      (error) => reject(new Error(error.code === PERMISSION_DENIED
        ? 'To search by distance, allow Adopet to use your location in the browser.'
        : 'Your location could not be found. Showing animals at any distance.')),
      { timeout: 10_000, maximumAge: 600_000 },
    )
  })
}
