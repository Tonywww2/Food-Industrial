"""Stable review groups. A species owns its complete set of textures, including shared wild variants."""
import json

from lib import paths

BASE = {
    'paddy': '稻谷', 'chili_pepper': '辣椒', 'stevia': '甜菊', 'turmeric_rhizome': '姜黄',
    'mint': '薄荷', 'rosemary': '迷迭香', 'indigo_plant': '蓼蓝', 'gardenia': '栀子',
    'vanilla': '香荚兰', 'gelidium': '石花菜', 'eucheuma': '麒麟菜', 'laver': '紫菜', 'oyster_reef': '蚝礁',
    'rubber': '橡胶树',
}

BATCHES = [s.split() for s in (
    'tomato corn cabbage paddy chili_pepper pineapple',
    'red_rice glutinous_paddy barley sorghum oats',
    'garlic onion scallion leek chives',
    'napa_cabbage spinach mustard red_amaranth celery parsley',
    'red_radish horseradish wasabi purple_sweet_potato peanut jerusalem_artichoke',
    'ginger turmeric_rhizome galangal amomum cardamom grains_of_paradise',
    'cucumber monk_fruit hops pepper bird_eye_chili',
    'soybean mung_bean adzuki_bean black_soybean broad_bean guar',
    'sesbania sicklepod fenugreek alfalfa sesame flax',
    'black_mustard white_mustard rape safflower roselle marigold',
    'mint peppermint scotch_spearmint spearmint lemon_balm patchouli',
    'basil stevia perilla thyme summer_savory winter_savory',
    'citronella lemongrass aloe tarragon rosemary',
    'angelica angelica_dahurica lovage costus chicory',
    'sweet_fennel fennel cumin anise caraway coriander',
    'dill indigo_plant clary_sage rose_geranium crimson_glory_rose ambrette',
    'lavender lavandin tuberose sweet_violet saffron',
    'marjoram chrysanthemum roman_chamomile',
    'coreopsis german_chamomile immortelle jambu canadian_fleabane evening_primrose',
    'shiitake tree_moss oakmoss candelilla yucca',
    'vetiver nutgrass palmarosa orris katemfe',
    'gromwell licorice nardostachys atractylodes valerian gentian',
    'asafoetida galbanum opoponax sarsaparilla canadian_snakeroot',
    'sand_sagebrush davana wormwood rue damiana',
    'rabdosia conehead_thyme spanish_sage pennyroyal hyssop spike_lavender',
    'horehound sage mexican_oregano dittany_of_crete red_clover tragacanth',
    'marshmallow vanilla gelidium eucheuma laver oyster_reef',
    'gardenia blackcurrant sea_buckthorn cherokee_rose haskap coffee',
    'annatto tara juniper dog_rose cubeb guarana',
    'murraya cassie jasmine_grandiflorum jasmine_sambac jasmine_officinale aglaia',
    'wild_rose boronia elder broom buchu wintergreen',
    'vitex rockrose yerba_santa mountain_pine sichuan_pepper',
    'grape tea litsea',
    'rubber coconut oil_palm carnauba papaya',
    'thuja torreya chinese_cypress pine balsam_fir',
    'orange lemon bitter_orange bergamot fingered_citron pummelo',
    'mandarin tangerine tangelo yuzu daidai',
    'mulberry bayberry hawthorn ume longan jujube',
    'tamarind carob honeylocust tallow_tree malania walnut',
    'nutmeg star_anise kola peruvian_pepper apricot bitter_almond',
    'clove michelia osmanthus pagoda_tree ylang_ylang cananga',
    'broadleaf_peppermint blue_gum tea_tree cajeput mimosa',
    'bay_laurel pimento mate west_indian_bay american_chestnut peach',
    'quillaja gum_ghatti karaya gum_arabic fig camphor',
    'tolu sugar_maple guaiac sandalwood cascarilla oriental_sweetgum',
    'frankincense myrrh rosewood cascara peru_balsam amyris',
    'black_cherry elemi hickory benzoin quassia cinchona',
    'mountain_maple copaiba catechu angostura ceylon_cinnamon massoia',
    'cassia balata jelutong sorva sapodilla',
    # 2026-12-17: the round's three new plants (review 2026-12 §3.6 rows 1, 10, 11)
    'castor grapefruit lime',
)]


def species():
    data = json.loads((paths.TABLES / 'world_sources.json').read_text(encoding='utf-8'))
    table = {key: dict(id=key, zh=name, kind='base') for key, name in BASE.items()}
    for kind in ('crops', 'wild', 'trees'):
        for row in data[kind]:
            table[row['id']] = dict(row, kind=kind)
    order = [name for batch in BATCHES for name in batch]
    if (len(order) != len(set(order)) or set(order) != table.keys()
            or not all(1 <= len(batch) <= 6 for batch in BATCHES)):
        raise ValueError(f'Plant batches must cover every species once: {set(order) ^ table.keys()}')
    return table


def filenames(row):
    name = row['id']
    if name == 'rubber' or (row['kind'] == 'trees' and row['form'] != 'bush'):
        yield name + '_sapling'
        yield name + '_leaves'
        if row.get('flower'):
            yield name + '_leaves_flowering'
        if row.get('fruit'):
            yield name + '_leaves_fruiting'
        if name == 'rubber' or row['trunk'] == 'own':
            yield name + '_log'
            yield name + '_log_top'
    elif name in ('gelidium', 'eucheuma', 'laver', 'oyster_reef'):
        yield name
    else:
        if row['kind'] == 'crops':
            name += '_crop'
        if row['kind'] == 'wild':
            name = 'wild_' + name
        if row.get('form') == 'bush' or name == 'gardenia':
            name += '_bush'
        for stage in range(3 if name == 'vanilla' else 4):
            yield f'{name}_stage{stage}'
