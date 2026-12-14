// Loads Stripe.js from Stripe's own site, as Stripe requires, so card numbers are typed into
// Stripe's secure field and never pass through our app or server.

const STRIPE_JS_URL = 'https://js.stripe.com/v3/'

let scriptLoading = null
const instances = {}

function loadScript() {
  if (window.Stripe) return Promise.resolve(window.Stripe)
  if (!scriptLoading) {
    scriptLoading = new Promise((resolve, reject) => {
      const script = document.createElement('script')
      script.src = STRIPE_JS_URL
      script.async = true
      script.onload = () =>
        window.Stripe ? resolve(window.Stripe) : reject(new Error('Stripe.js loaded but is not available.'))
      script.onerror = () => {
        scriptLoading = null
        script.remove()
        reject(new Error('Could not load Stripe. Check your internet connection and try again.'))
      }
      document.head.appendChild(script)
    })
  }
  return scriptLoading
}

// One Stripe instance per publishable key.
export async function loadStripe(publishableKey) {
  if (!instances[publishableKey]) {
    const Stripe = await loadScript()
    instances[publishableKey] = Stripe(publishableKey)
  }
  return instances[publishableKey]
}
