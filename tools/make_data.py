"""Writes the Sleds & Skates JSON assets and data (models, item definitions, equipment, block state,
recipes, tags, loot, advancements, lang). Usage: python3 tools/make_data.py <common/src/main/resources>"""
import json
import os
import sys

NS = 'sledsandskates'
WOODS = ['oak', 'spruce', 'birch', 'jungle', 'acacia', 'dark_oak', 'mangrove', 'cherry', 'pale_oak', 'poplar',
         'bamboo', 'crimson', 'warped']
RED_HANDLE = -0x3FC6D5  # 0xFFC0392B as a signed int


def write(root, path, data):
    full = os.path.join(root, path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    with open(full, 'w') as f:
        json.dump(data, f, indent=2)
        f.write('\n')


def ns(x):
    return f'{NS}:{x}'


def title(wood):
    return ' '.join(w.capitalize() for w in wood.split('_'))


def planks(wood):
    return 'minecraft:bamboo_planks' if wood == 'bamboo' else f'minecraft:{wood}_planks'


def cube(frm, to, tex, tint=False):
    faces = {}
    for face in ['north', 'south', 'east', 'west', 'up', 'down']:
        f = {'texture': tex}
        if tint:
            f['tintindex'] = 0
        faces[face] = f
    return {'from': frm, 'to': to, 'faces': faces}


def curling_stone_model():
    body = '#body'
    elements = [
        cube([3, 0, 4], [13, 4, 12], body),
        cube([4, 0, 3], [12, 4, 13], body),
        cube([4, 4, 4], [12, 5, 12], body),
        cube([7.5, 5, 5], [8.5, 7, 6], '#handle', tint=True),
        cube([7, 7, 5], [9, 8, 11], '#handle', tint=True),
        cube([6, 0.5, 6], [10, 4.5, 10], '#band'),
    ]
    elements[-1]['from'] = [2.9, 1.5, 3.9]
    elements[-1]['to'] = [13.1, 2.5, 12.1]
    return {
        'textures': {'body': 'minecraft:block/polished_granite', 'band': 'minecraft:block/polished_andesite',
                     'handle': ns('block/curling_stone_handle'), 'particle': 'minecraft:block/polished_granite'},
        'elements': elements,
        'display': {
            'gui': {'rotation': [30, 225, 0], 'translation': [0, 2, 0], 'scale': [1.0, 1.0, 1.0]},
            'ground': {'translation': [0, 3, 0], 'scale': [0.5, 0.5, 0.5]},
            'fixed': {'rotation': [90, 0, 0], 'scale': [0.8, 0.8, 0.8]},
            'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.5, 0.5, 0.5]},
            'thirdperson_lefthand': {'rotation': [75, 225, 0], 'translation': [0, 2.5, 0], 'scale': [0.5, 0.5, 0.5]},
            'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [1, 1, -2], 'scale': [0.4, 0.4, 0.4]},
            'firstperson_lefthand': {'rotation': [0, 225, 0], 'translation': [1, 1, -2], 'scale': [0.4, 0.4, 0.4]},
        },
    }


def advancement(name, icon, frame, parent='minecraft:adventure/root'):
    return {
        'parent': parent,
        'criteria': {'done': {'trigger': 'minecraft:impossible'}},
        'requirements': [['done']],
        'display': {'icon': {'id': icon}, 'frame': frame,
                    'title': {'translate': f'advancements.{NS}.{name}.title'},
                    'description': {'translate': f'advancements.{NS}.{name}.description'}},
    }


def main(root):
    a = f'assets/{NS}'
    d = f'data/{NS}'
    # ---- item models + definitions
    flat = ['ice_skates', 'broom', 'curling_house'] + [f'{w}_sled' for w in WOODS] + [f'{w}_chest_sled' for w in WOODS]
    for name in flat:
        parent = 'minecraft:item/handheld' if name == 'broom' else 'minecraft:item/generated'
        write(root, f'{a}/models/item/{name}.json', {'parent': parent, 'textures': {'layer0': ns('item/' + name)}})
        write(root, f'{a}/items/{name}.json', {'model': {'type': 'minecraft:model', 'model': ns('item/' + name)}})
    write(root, f'{a}/models/item/curling_stone.json', curling_stone_model())
    write(root, f'{a}/items/curling_stone.json', {'model': {'type': 'minecraft:model', 'model': ns('item/curling_stone'),
                                                            'tints': [{'type': 'minecraft:dye', 'default': RED_HANDLE}]}})
    write(root, f'{a}/equipment/ice_skates.json', {'layers': {'humanoid': [{'texture': ns('ice_skates')}]}})

    # ---- curling house: a carpet whose rings are drawn three blocks wide around it
    write(root, f'{a}/blockstates/curling_house.json', {'variants': {'': {'model': ns('block/curling_house')}}})
    write(root, f'{a}/models/block/curling_house.json', {
        'ambientocclusion': False,
        'textures': {'rings': ns('block/curling_house'), 'particle': ns('block/curling_house')},
        'elements': [
            {'from': [-16, 0, -16], 'to': [32, 1, 32], 'shade': False,
             'faces': {'up': {'uv': [0, 0, 16, 16], 'texture': '#rings'},
                       'down': {'uv': [0, 0, 16, 16], 'texture': '#rings', 'cullface': 'down'}}},
        ],
    })
    write(root, f'data/{NS}/loot_table/blocks/curling_house.json', {
        'type': 'minecraft:block',
        'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': ns('curling_house')}],
                   'conditions': [{'condition': 'minecraft:survives_explosion'}]}],
        'random_sequence': ns('blocks/curling_house')})

    # ---- tags
    write(root, 'data/minecraft/tags/item/foot_armor.json', {'values': [ns('ice_skates')]})
    write(root, f'{d}/tags/item/repairs_ice_skates.json', {'values': ['minecraft:iron_ingot']})
    write(root, f'{d}/tags/block/sled_snow.json', {'values': ['minecraft:snow', 'minecraft:snow_block', 'minecraft:powder_snow']})
    sled_types = [ns(f'{w}_sled') for w in WOODS] + [ns(f'{w}_chest_sled') for w in WOODS]
    write(root, 'data/minecraft/tags/entity_type/powder_snow_walkable_mobs.json', {'values': sled_types})
    write(root, f'{d}/tags/item/sleds.json', {'values': [ns(f'{w}_sled') for w in WOODS]})
    write(root, f'{d}/tags/item/chest_sleds.json', {'values': [ns(f'{w}_chest_sled') for w in WOODS]})

    # ---- recipes
    r = f'{d}/recipe'
    write(root, f'{r}/ice_skates.json', {'type': 'minecraft:crafting_shaped', 'category': 'equipment',
                                         'pattern': [' L ', 'I I'],
                                         'key': {'L': 'minecraft:leather_boots', 'I': 'minecraft:iron_ingot'},
                                         'result': {'id': ns('ice_skates')}})
    write(root, f'{r}/curling_stone.json', {'type': 'minecraft:crafting_shaped', 'category': 'misc',
                                            'pattern': [' N ', 'GGG'],
                                            'key': {'N': 'minecraft:iron_nugget', 'G': 'minecraft:polished_granite'},
                                            'result': {'id': ns('curling_stone')}})
    write(root, f'{r}/curling_stone_dyed.json', {'type': 'minecraft:crafting_dye', 'dye': '#minecraft:dyes',
                                                 'target': ns('curling_stone'), 'result': {'id': ns('curling_stone')}})
    write(root, f'{r}/broom.json', {'type': 'minecraft:crafting_shaped', 'category': 'equipment',
                                    'pattern': ['  S', ' S ', 'W  '],
                                    'key': {'S': 'minecraft:stick', 'W': 'minecraft:wheat'},
                                    'result': {'id': ns('broom')}})
    write(root, f'{r}/curling_house.json', {'type': 'minecraft:crafting_shapeless', 'category': 'misc',
                                            'ingredients': ['minecraft:blue_carpet', 'minecraft:white_carpet', 'minecraft:red_carpet'],
                                            'result': {'id': ns('curling_house')}})
    for w in WOODS:
        write(root, f'{r}/{w}_sled.json', {'type': 'minecraft:crafting_shaped', 'category': 'misc', 'group': 'sled',
                                           'pattern': ['PPP', 'S S'],
                                           'key': {'P': planks(w), 'S': 'minecraft:stick'},
                                           'result': {'id': ns(f'{w}_sled')}})
        write(root, f'{r}/{w}_chest_sled.json', {'type': 'minecraft:crafting_shapeless', 'category': 'misc',
                                                 'group': 'chest_sled',
                                                 'ingredients': ['minecraft:chest', ns(f'{w}_sled')],
                                                 'result': {'id': ns(f'{w}_chest_sled')}})

    # ---- advancements (granted from code)
    adv = f'{d}/advancement'
    write(root, f'{adv}/downhill_from_here.json', advancement('downhill_from_here', ns('spruce_sled'), 'task'))
    write(root, f'{adv}/triple_spin.json', advancement('triple_spin', ns('ice_skates'), 'task'))
    write(root, f'{adv}/thin_ice.json', advancement('thin_ice', 'minecraft:brittle_ice', 'challenge', ns('triple_spin')))
    write(root, f'{adv}/on_the_button.json', advancement('on_the_button', ns('curling_stone'), 'goal'))

    # ---- lang
    lang = {
        'itemGroup.sledsandskates': 'Sleds & Skates',
        'item.sledsandskates.ice_skates': 'Ice Skates',
        'item.sledsandskates.curling_stone': 'Curling Stone',
        'item.sledsandskates.broom': 'Broom',
        'block.sledsandskates.curling_house': 'Curling House',
        'entity.sledsandskates.curling_stone': 'Curling Stone',
        'message.sledsandskates.stone_in_house': 'Stone in the house, %s blocks from the button',
        'advancements.sledsandskates.downhill_from_here.title': 'Downhill From Here',
        'advancements.sledsandskates.downhill_from_here.description': 'Ride a sled 100 blocks downhill without stopping',
        'advancements.sledsandskates.triple_spin.title': 'Triple Spin',
        'advancements.sledsandskates.triple_spin.description': 'Spin three times in one glide on Ice Skates',
        'advancements.sledsandskates.thin_ice.title': 'Thin Ice',
        'advancements.sledsandskates.thin_ice.description': 'Skate across 20 Brittle Ice blocks without cracking any',
        'advancements.sledsandskates.on_the_button.title': 'On the Button',
        'advancements.sledsandskates.on_the_button.description': 'Slide a Curling Stone to rest on the center of a Curling House',
    }
    for w in WOODS:
        lang[f'item.sledsandskates.{w}_sled'] = f'{title(w)} Sled'
        lang[f'item.sledsandskates.{w}_chest_sled'] = f'{title(w)} Sled with Chest'
        lang[f'entity.sledsandskates.{w}_sled'] = f'{title(w)} Sled'
        lang[f'entity.sledsandskates.{w}_chest_sled'] = f'{title(w)} Sled with Chest'
    write(root, f'{a}/lang/en_us.json', lang)


if __name__ == '__main__':
    main(sys.argv[1])
