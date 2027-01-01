const PERMISSION_DENIED = 1
const KEY = 'adopet.place'

// Two decimals are about 1 km: enough for a distance filter, without sending the exact address.
const round = (degrees) => Math.round(degrees * 100) / 100

/** The place found earlier in this browser tab, so that a reload does not ask the user again. */
export function rememberedPlace() {
  try {
    return JSON.parse(sessionStorage.getItem(KEY))
  } catch {
    return null
  }
}

function remember(place) {
  try {
    sessionStorage.setItem(KEY, JSON.stringify(place))
  } catch {
    // Without storage, the browser is asked again after a reload.
  }
}

/** The browser's permission for this site, or null in a browser that does not tell. */
async function permission() {
  try {
    return await navigator.permissions.query({ name: 'geolocation' })
  } catch {
    return null
  }
}

/** The browser reports "denied" for several reasons, and the user can only act on the right one. */
async function problem(error) {
  if (error.code !== PERMISSION_DENIED) return 'Your location could not be found. Please try again.'
  if (!window.isSecureContext) return 'Browsers share your location only with a secure address (https).'
  const state = (await permission())?.state
  if (state === 'granted') return 'This site may use your location, but location is turned off on your device. Turn it on in the device settings, then try again.'
  if (state === 'denied') return 'Location is blocked for this site. Allow it in the site settings next to the address bar, then try again.'
  return 'To search by distance, allow Adopet to use your location when the browser asks.'
}

/** Asks the browser where the user is. The browser asks the user for permission first. */
export function currentPlace() {
  return new Promise((resolve, reject) => {
    if (!navigator.geolocation) {
      reject(new Error('This browser cannot share your location.'))
      return
    }
    navigator.geolocation.getCurrentPosition(
      ({ coords }) => {
        const place = { lat: round(coords.latitude), lng: round(coords.longitude) }
        remember(place)
        resolve(place)
      },
      async (error) => reject(new Error(await problem(error))),
      { timeout: 20_000, maximumAge: 600_000 },
    )
  })
}

/** Runs the callback when the user allows the location in the browser's settings, until the signal stops it. */
export async function onLocationAllowed(callback, signal) {
  const status = await permission()
  status?.addEventListener('change', () => {
    if (status.state === 'granted') callback()
  }, { signal })
}
