// Apex Ascension - hide the Ender IO generators that server_scripts/apex_enderio.js removes.
JEIEvents.hideItems(event => {
  ;['stirling_generator', 'soul_engine', 'energetic_photovoltaic_module', 'pulsating_photovoltaic_module',
    'vibrant_photovoltaic_module', 'photovoltaic_plate', 'photovoltaic_composite', 'creative_power']
    .forEach(n => { if (Item.exists('enderio:' + n)) event.hide('enderio:' + n) })
})
